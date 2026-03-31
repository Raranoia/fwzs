package com.house.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.house.common.exception.BusinessException;
import com.house.dao.entity.Appointment;
import com.house.dao.entity.House;
import com.house.dao.mapper.AppointmentMapper;
import com.house.dao.mapper.FavoriteMapper;
import com.house.dao.entity.Favorite;
import com.house.dao.mapper.HouseMapper;
import com.house.dao.entity.User;
import com.house.dao.mapper.UserMapper;
import com.house.dto.request.AppointmentRequest;
import com.house.dto.response.AppointmentListDTO;
import com.house.service.AppointmentService;
import com.house.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentMapper appointmentMapper;
    private final HouseMapper houseMapper;
    private final FavoriteMapper favoriteMapper;
    private final UserMapper userMapper;
    private final MessageService messageService;

    @Override
    public Long makeAppointment(AppointmentRequest request, Long userId) {
        // 同一房源，存在未拒绝/未删除的预约时禁止重复预约
        long exists = appointmentMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Appointment>()
                        .eq(Appointment::getUserId, userId)
                        .eq(Appointment::getHouseId, request.getHouseId())
                        .ne(Appointment::getStatus, 2));
        if (exists > 0) {
            throw new BusinessException("该房源已有预约记录，请勿重复预约");
        }

        Appointment appointment = new Appointment();
        BeanUtils.copyProperties(request, appointment);
        appointment.setUserId(userId);

        // 设置用户/房东联系电话
        User user = userMapper.selectById(userId);
        House house = houseMapper.selectById(request.getHouseId());
        User owner = (house != null && house.getOwnerId() != null)
                ? userMapper.selectById(house.getOwnerId())
                : null;
        appointment.setUserPhone(user != null && user.getPhone() != null ? user.getPhone() : "");
        appointment.setOwnerPhone(owner != null && owner.getPhone() != null ? owner.getPhone() : "");

        appointment.setStatus(0);
        appointment.setCreateTime(LocalDateTime.now());
        appointmentMapper.insert(appointment);

        // 发送预约消息给房东
        if (house != null && house.getOwnerId() != null) {
            String title = "新的看房预约";
            String content = "您的房源【" + house.getTitle() + "】有新的看房预约，预约时间："
                    + request.getAppointmentTime();
            messageService.sendMessage(house.getOwnerId(), 2, title, content, appointment.getId(), "APPOINTMENT");
        }
        return appointment.getId();
    }

    @Override
    public IPage<AppointmentListDTO> listUserAppointments(Long userId, int pageNo, int pageSize) {
        Page<Appointment> page = new Page<>(pageNo, pageSize);
        IPage<Appointment> raw = appointmentMapper.selectPage(page,
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Appointment>()
                        .and(w -> w.eq(Appointment::getUserId, userId)
                                .or().inSql(Appointment::getHouseId,
                                        "SELECT id FROM house WHERE owner_id = " + userId))
                        .orderByDesc(Appointment::getCreateTime));
        List<AppointmentListDTO> dtos = raw.getRecords().stream().map(a -> {
            AppointmentListDTO dto = new AppointmentListDTO();
            dto.setId(a.getId());
            dto.setUserId(a.getUserId());
            dto.setHouseId(a.getHouseId());
            dto.setAppointmentTime(a.getAppointmentTime());
            dto.setStatus(a.getStatus());
            dto.setUserPhone(a.getUserPhone());
            dto.setOwnerPhone(a.getOwnerPhone());
            dto.setCreateTime(a.getCreateTime());
            House h = houseMapper.selectById(a.getHouseId());
            if (h != null) dto.setOwnerId(h.getOwnerId());
            return dto;
        }).collect(Collectors.toList());
        Page<AppointmentListDTO> result = new Page<>(raw.getCurrent(), raw.getSize(), raw.getTotal());
        result.setRecords(dtos);
        return result;
    }

    @Override
    public void cancelAppointment(Long appointmentId, Long userId) {
        Appointment appt = appointmentMapper.selectById(appointmentId);
        if (appt == null || !appt.getUserId().equals(userId)) {
            throw new BusinessException("无权取消该预约");
        }
        if (appt.getStatus() == 2) {
            throw new BusinessException("该预约已拒绝，无法再次操作");
        }
        appt.setStatus(2); // 已拒绝 / 已取消
        appointmentMapper.updateById(appt);

        House house = houseMapper.selectById(appt.getHouseId());
        if (house != null && house.getOwnerId() != null) {
            // 通知房东
            messageService.sendMessage(house.getOwnerId(), 2,
                    "预约已取消",
                    "访客取消了对房源【" + house.getTitle() + "】的看房预约。",
                    appt.getId(), "APPOINTMENT");
        }
        // 通知预约发起方自己（确认信息）
        messageService.sendMessage(userId, 2,
                "预约已取消",
                "您已取消对房源【" + (house != null ? house.getTitle() : "") + "】的看房预约。",
                appt.getId(), "APPOINTMENT");
    }

    @Override
    public void acceptAppointment(Long appointmentId, Long ownerId) {
        Appointment appt = appointmentMapper.selectById(appointmentId);
        if (appt == null) {
            throw new BusinessException("预约不存在");
        }
        House house = houseMapper.selectById(appt.getHouseId());
        if (house == null || !house.getOwnerId().equals(ownerId)) {
            throw new BusinessException("无权处理该预约");
        }
        if (appt.getStatus() == 2) {
            throw new BusinessException("该预约已拒绝，无法再次操作");
        }
        appt.setStatus(1); // 已处理
        appointmentMapper.updateById(appt);

        // 已接受的预约，将房源加入预约发起方的收藏
        long count = favoriteMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, appt.getUserId())
                        .eq(Favorite::getHouseId, appt.getHouseId()));
        if (count == 0) {
            Favorite fav = new Favorite();
            fav.setUserId(appt.getUserId());
            fav.setHouseId(appt.getHouseId());
            fav.setCreateTime(LocalDateTime.now());
            favoriteMapper.insert(fav);
        }

        // 通知预约发起方
        messageService.sendMessage(appt.getUserId(), 2,
                "预约已接受",
                "房东已接受您对房源【" + house.getTitle() + "】的看房预约，该房源已加入您的收藏。",
                appt.getId(), "APPOINTMENT");
    }

    @Override
    public void rejectAppointment(Long appointmentId, Long ownerId) {
        Appointment appt = appointmentMapper.selectById(appointmentId);
        if (appt == null) {
            throw new BusinessException("预约不存在");
        }
        House house = houseMapper.selectById(appt.getHouseId());
        if (house == null || !house.getOwnerId().equals(ownerId)) {
            throw new BusinessException("无权处理该预约");
        }
        if (appt.getStatus() == 2) {
            throw new BusinessException("该预约已拒绝，无法再次操作");
        }
        appt.setStatus(2); // 已拒绝
        appointmentMapper.updateById(appt);

        // 通知预约发起方
        messageService.sendMessage(appt.getUserId(), 2,
                "预约已拒绝",
                "房东已拒绝您对房源【" + house.getTitle() + "】的看房预约。",
                appt.getId(), "APPOINTMENT");
    }

    @Override
    public void deleteAppointment(Long appointmentId, Long userId) {
        Appointment appt = appointmentMapper.selectById(appointmentId);
        if (appt == null || !appt.getUserId().equals(userId)) {
            throw new BusinessException("无权删除该预约");
        }
        if (appt.getStatus() != 2) {
            throw new BusinessException("仅已拒绝的预约可删除");
        }
        appointmentMapper.deleteById(appointmentId);
    }
}

