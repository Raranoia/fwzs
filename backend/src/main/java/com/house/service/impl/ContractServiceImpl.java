package com.house.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.house.common.constant.ContractStatus;
import com.house.common.constant.HouseStatus;
import com.house.common.constant.OrderStatus;
import com.house.common.exception.BusinessException;
import com.house.dao.entity.Contract;
import com.house.dao.entity.House;
import com.house.dao.entity.Order;
import com.house.dao.entity.User;
import com.house.dao.entity.UserAddress;
import com.house.dao.mapper.ContractMapper;
import com.house.dao.mapper.HouseMapper;
import com.house.dao.mapper.OrderMapper;
import com.house.dao.mapper.UserAddressMapper;
import com.house.dao.mapper.UserMapper;
import com.house.service.ContractService;
import com.house.service.MessageService;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ContractServiceImpl implements ContractService {

    private final ContractMapper contractMapper;
    private final OrderMapper orderMapper;
    private final HouseMapper houseMapper;
    private final UserMapper userMapper;
    private final UserAddressMapper userAddressMapper;
    private final MessageService messageService;

    @Value("${file.upload-dir:files}")
    private String uploadDir;

    @Override
    @Transactional
    public Long generateContract(Long orderId, Long landlordId, Long tenantId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        House house = houseMapper.selectById(order.getHouseId());
        if (house == null) {
            throw new BusinessException("房源不存在");
        }
        User landlord = userMapper.selectById(landlordId);
        User tenant = userMapper.selectById(tenantId);
        if (landlord == null || tenant == null) {
            throw new BusinessException("用户不存在");
        }
        // 合同需要双方真实姓名、身份证、手机号，未完善时给出明确提示
        if (!StringUtils.hasText(landlord.getRealName()) || !StringUtils.hasText(landlord.getIdCard())
                || !StringUtils.hasText(landlord.getPhone())) {
            throw new BusinessException("房东尚未完善个人资料（真实姓名、身份证、手机号），无法生成合同");
        }
        if (!StringUtils.hasText(tenant.getRealName()) || !StringUtils.hasText(tenant.getIdCard())
                || !StringUtils.hasText(tenant.getPhone())) {
            throw new BusinessException("请先在个人中心完善真实姓名、身份证号与手机号后再下单");
        }
        UserAddress landlordAddr = findDefaultAddress(landlordId);
        UserAddress tenantAddr = findDefaultAddress(tenantId);
        if (landlordAddr == null) {
            throw new BusinessException("房东尚未设置默认地址，无法生成合同");
        }
        if (tenantAddr == null) {
            throw new BusinessException("请先在个人中心设置默认地址后再下单");
        }

        Contract contract = new Contract();
        contract.setContractNo("C" + UUID.randomUUID().toString().replace("-", ""));
        contract.setOrderId(orderId);
        contract.setLandlordId(landlordId);
        contract.setTenantId(tenantId);
        contract.setHouseId(order.getHouseId());
        contract.setContractType(order.getOrderType());
        // 甲方信息（已校验非空，此处安全）
        contract.setLandlordName(landlord.getRealName());
        contract.setLandlordIdCard(landlord.getIdCard());
        contract.setLandlordPhone(landlord.getPhone());
        contract.setLandlordAddress(buildAddress(landlordAddr));
        // 乙方信息
        contract.setTenantName(tenant.getRealName());
        contract.setTenantIdCard(tenant.getIdCard());
        contract.setTenantPhone(tenant.getPhone());
        contract.setTenantAddress(buildAddress(tenantAddr));
        // 房屋信息
        contract.setHouseFullAddress(buildAddress(house.getProvince(), house.getCity(), house.getDistrict(),
                house.getAddress()));
        contract.setHouseArea(house.getArea() != null ? house.getArea() : java.math.BigDecimal.ZERO);
        // 金额字段初始化
        if (order.getOrderType() != null && order.getOrderType() == 1) {
            // 租赁：默认 1 个月
            contract.setRentMonths(1);
            contract.setRentAmount(house.getPrice() != null ? house.getPrice() : java.math.BigDecimal.ZERO);
        } else {
            // 买卖：默认房源价格（空时避免 NOT NULL 约束报错）
            contract.setSalePrice(house.getPrice() != null ? house.getPrice() : java.math.BigDecimal.ZERO);
        }
        contract.setContractStatus(ContractStatus.DRAFT);
        contract.setLandlordEdited(false);
        contract.setTenantEdited(false);
        contract.setCreateTime(LocalDateTime.now());
        contractMapper.insert(contract);
        return contract.getId();
    }

    @Override
    public void signContract(Long contractId, Long userId, boolean isLandlord) {
        Contract contract = contractMapper.selectById(contractId);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        if (isLandlord) {
            if (!contract.getLandlordId().equals(userId)) {
                throw new BusinessException("不是该合同房东");
            }
            contract.setLandlordSignTime(now);
        } else {
            if (!contract.getTenantId().equals(userId)) {
                throw new BusinessException("不是该合同租客/买家");
            }
            contract.setTenantSignTime(now);
        }
        contractMapper.updateById(contract);
    }

    @Override
    public IPage<Contract> listUserContracts(Long userId, int pageNo, int pageSize) {
        Page<Contract> page = new Page<>(pageNo, pageSize);
        return contractMapper.selectPage(page,
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Contract>()
                        .and(w -> w.eq(Contract::getLandlordId, userId)
                                .or().eq(Contract::getTenantId, userId))
                        .orderByDesc(Contract::getCreateTime));
    }

    @Override
    public Contract getContractDetail(Long contractId, Long userId) {
        Contract contract = contractMapper.selectById(contractId);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        ensureParticipant(contract, userId);
        return contract;
    }

    @Override
    @Transactional
    public void editContract(Long contractId, Long userId, Contract edited) {
        Contract contract = contractMapper.selectById(contractId);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        ensureParticipant(contract, userId);
        if (contract.getContractStatus() != null
                && (contract.getContractStatus() == ContractStatus.COMPLETED
                || contract.getContractStatus() == ContractStatus.TERMINATED)) {
            throw new BusinessException("当前合同状态不允许编辑");
        }

        // 校验双方信息是否完整
        if (!hasPersonInfo(contract.getLandlordName(), contract.getLandlordIdCard(),
                contract.getLandlordPhone(), contract.getLandlordAddress())
                || !hasPersonInfo(contract.getTenantName(), contract.getTenantIdCard(),
                contract.getTenantPhone(), contract.getTenantAddress())) {
            throw new BusinessException("请先在个人中心完善双方的真实姓名、身份证号、联系电话与默认地址信息");
        }

        House house = houseMapper.selectById(contract.getHouseId());
        if (house == null) {
            throw new BusinessException("房源不存在");
        }

        // 仅允许修改金额相关字段
        if (contract.getContractType() != null && contract.getContractType() == 1) {
            // 租赁
            contract.setRentStartDate(edited.getRentStartDate());
            contract.setRentEndDate(edited.getRentEndDate());
            contract.setRentMonths(edited.getRentMonths());
            if (edited.getRentMonths() != null && house.getPrice() != null) {
                contract.setRentAmount(house.getPrice().multiply(
                        java.math.BigDecimal.valueOf(edited.getRentMonths())));
            }
        } else {
            // 买卖
            if (edited.getSalePrice() != null) {
                contract.setSalePrice(edited.getSalePrice());
            }
        }

        // 标记当前方已编辑
        boolean isLandlord = contract.getLandlordId() != null && contract.getLandlordId().equals(userId);
        if (isLandlord) {
            contract.setLandlordEdited(true);
        } else {
            contract.setTenantEdited(true);
        }

        // 草稿进入待签署
        if (contract.getContractStatus() == null
                || contract.getContractStatus() == ContractStatus.DRAFT) {
            contract.setContractStatus(ContractStatus.PENDING_SIGN);
        }
        contractMapper.updateById(contract);

        // 通知对方：已编辑合同
        Long receiverId = isLandlord ? contract.getTenantId() : contract.getLandlordId();
        if (receiverId != null) {
            String title = "交易提醒";
            String content = "对方已编辑好合同，请登录系统确认合同内容。";
            messageService.sendMessage(receiverId, 3, title, content, contractId, "CONTRACT");
        }
    }

    @Override
    @Transactional
    public void confirmContract(Long contractId, Long userId) {
        Contract contract = contractMapper.selectById(contractId);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        ensureParticipant(contract, userId);
        if (contract.getContractStatus() == null
                || contract.getContractStatus() != ContractStatus.PENDING_SIGN) {
            throw new BusinessException("当前合同状态不允许确认");
        }
        if (!Boolean.TRUE.equals(contract.getLandlordEdited())
                || !Boolean.TRUE.equals(contract.getTenantEdited())) {
            throw new BusinessException("双方尚未完成合同编辑，无法确认");
        }

        Order order = orderMapper.selectById(contract.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        House house = houseMapper.selectById(contract.getHouseId());
        if (house == null) {
            throw new BusinessException("房源不存在");
        }

        // 根据合同类型计算订单金额
        java.math.BigDecimal amount;
        if (contract.getContractType() != null && contract.getContractType() == 1) {
            amount = contract.getRentAmount();
        } else {
            amount = contract.getSalePrice();
        }
        if (amount == null) {
            throw new BusinessException("合同金额为空，无法确认");
        }

        LocalDateTime now = LocalDateTime.now();

        // 更新订单
        order.setTotalAmount(amount);
        order.setPaymentStatus(OrderStatus.PAID);
        order.setPaymentTime(now);
        order.setTransactionNo("CONTRACT-" + System.currentTimeMillis());
        orderMapper.updateById(order);

        // 更新房源状态
        if (contract.getContractType() != null && contract.getContractType() == 1) {
            house.setStatus(HouseStatus.RENTED);
        } else {
            house.setStatus(HouseStatus.SOLD);
        }
        house.setUpdateTime(now);
        houseMapper.updateById(house);

        // 更新合同状态与签署时间（合同完成时间即双方签署时间）
        contract.setContractStatus(ContractStatus.COMPLETED);
        contract.setTransactionDate(LocalDate.now());
        contract.setLandlordSignTime(now);
        contract.setTenantSignTime(now);

        // 生成 PDF
        try {
            String fileName = contract.getContractNo() + ".pdf";
            Path dir = Paths.get(uploadDir).toAbsolutePath().resolve("contracts");
            Files.createDirectories(dir);
            Path filePath = dir.resolve(fileName);
            generatePdf(filePath.toString(), contract, order);
            contract.setContractFileUrl("/files/contracts/" + fileName);
        } catch (Exception e) {
            e.printStackTrace();
        }
        contractMapper.updateById(contract);

        // 通知双方：交易完成
        String houseTitle = house.getTitle();
        String title = "交易提醒";
        String content = "房源【" + (houseTitle == null ? "" : houseTitle) + "】的交易已完成，合同已生成，可在合同管理中查看并下载。";
        if (contract.getLandlordId() != null) {
            messageService.sendMessage(contract.getLandlordId(), 3, title, content, contractId, "CONTRACT");
        }
        if (contract.getTenantId() != null) {
            messageService.sendMessage(contract.getTenantId(), 3, title, content, contractId, "CONTRACT");
        }
    }

    @Override
    @Transactional
    public void cancelContract(Long contractId, Long userId) {
        Contract contract = contractMapper.selectById(contractId);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        ensureParticipant(contract, userId);
        if (contract.getContractStatus() != null
                && contract.getContractStatus() == ContractStatus.COMPLETED) {
            throw new BusinessException("已完成的合同不能取消");
        }

        contract.setContractStatus(ContractStatus.TERMINATED);
        contractMapper.updateById(contract);

        Order order = orderMapper.selectById(contract.getOrderId());
        if (order != null) {
            order.setPaymentStatus(OrderStatus.CANCELED);
            orderMapper.updateById(order);
        }

        String title = "交易提醒";
        String content = "该交易已取消。";
        if (contract.getLandlordId() != null) {
            messageService.sendMessage(contract.getLandlordId(), 3, title, content, contractId, "CONTRACT");
        }
        if (contract.getTenantId() != null) {
            messageService.sendMessage(contract.getTenantId(), 3, title, content, contractId, "CONTRACT");
        }
    }

    @Override
    @Transactional
    public void deleteContract(Long contractId, Long userId) {
        Contract contract = contractMapper.selectById(contractId);
        if (contract == null) {
            throw new BusinessException("合同不存在");
        }
        ensureParticipant(contract, userId);
        if (contract.getContractStatus() == null
                || contract.getContractStatus() != ContractStatus.TERMINATED) {
            throw new BusinessException("仅已终止的合同可以删除");
        }

        // 注意外键：contract.order_id -> order.id
        // 必须先删合同，再删订单，否则会触发外键约束导致 500
        contractMapper.deleteById(contractId);
        if (contract.getOrderId() != null) {
            orderMapper.deleteById(contract.getOrderId());
        }

        String title = "系统通知";
        String content = "该合同及对应订单已删除。";
        messageService.sendMessage(userId, 3, title, content, contractId, "CONTRACT");
    }

    private void generatePdf(String path, Contract contract, Order order) throws Exception {
        try (FileOutputStream fos = new FileOutputStream(path)) {
            Document document = new Document();
            PdfWriter.getInstance(document, fos);
            document.open();
            document.add(new Paragraph("租售合同"));
            document.add(new Paragraph("合同编号: " + contract.getContractNo()));
            document.add(new Paragraph("房源ID: " + contract.getHouseId()));
            document.add(new Paragraph("房东ID: " + contract.getLandlordId()));
            document.add(new Paragraph("租客/买家ID: " + contract.getTenantId()));
            document.add(new Paragraph("订单金额: " + order.getTotalAmount()));
            document.add(new Paragraph("生成时间: " + LocalDateTime.now()));
            document.close();
        }
    }

    private UserAddress findDefaultAddress(Long userId) {
        if (userId == null) {
            return null;
        }
        return userAddressMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userId)
                        .eq(UserAddress::getIsDefault, 1)
                        .last("limit 1"));
    }

    private String buildAddress(UserAddress addr) {
        if (addr == null) {
            return null;
        }
        return buildAddress(addr.getProvince(), addr.getCity(), addr.getDistrict(), addr.getDetailAddress());
    }

    private String buildAddress(String province, String city, String district, String detail) {
        StringBuilder sb = new StringBuilder();
        if (StringUtils.hasText(province)) {
            sb.append(province);
        }
        if (StringUtils.hasText(city)) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(city);
        }
        if (StringUtils.hasText(district)) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(district);
        }
        if (StringUtils.hasText(detail)) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(detail);
        }
        return sb.toString();
    }

    private void ensureParticipant(Contract contract, Long userId) {
        if (userId == null) {
            throw new BusinessException("未登录");
        }
        boolean isLandlord = contract.getLandlordId() != null && contract.getLandlordId().equals(userId);
        boolean isTenant = contract.getTenantId() != null && contract.getTenantId().equals(userId);
        if (!isLandlord && !isTenant) {
            throw new BusinessException("无权操作该合同");
        }
    }

    private boolean hasPersonInfo(String name, String idCard, String phone, String address) {
        return StringUtils.hasText(name)
                && StringUtils.hasText(idCard)
                && StringUtils.hasText(phone)
                && StringUtils.hasText(address);
    }
}

