package com.house.service.impl;

import com.house.dao.entity.Contract;
import com.house.service.ContractDocxService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ContractDocxServiceImpl implements ContractDocxService {

    @Override
    public byte[] generateDocx(Contract contract) {
        String templateName = (contract.getContractType() != null && contract.getContractType() == 2)
                ? "templates/house_sell.docx"
                : "templates/house_rental.docx";

        try (InputStream in = openTemplate(templateName)) {
            if (in == null) {
                return generateSimpleDocx(contract);
            }
            try (XWPFDocument doc = new XWPFDocument(in)) {
                Map<String, String> vars = buildVars(contract);
                replaceInDocument(doc, vars);
                return toBytes(doc);
            }
        } catch (Exception e) {
            // 模板损坏/不兼容时，降级为简版 docx，避免业务流程被卡死
            return generateSimpleDocx(contract);
        }
    }

    private InputStream openTemplate(String classpathPath) {
        try {
            ClassPathResource res = new ClassPathResource(classpathPath);
            return res.exists() ? res.getInputStream() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private Map<String, String> buildVars(Contract c) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("${CONTRACT_NO}", nvl(c.getContractNo()));
        m.put("${LANDLORD_NAME}", nvl(c.getLandlordName()));
        m.put("${LANDLORD_IDCARD}", nvl(c.getLandlordIdCard()));
        m.put("${LANDLORD_PHONE}", nvl(c.getLandlordPhone()));
        m.put("${LANDLORD_ADDRESS}", nvl(c.getLandlordAddress()));
        m.put("${TENANT_NAME}", nvl(c.getTenantName()));
        m.put("${TENANT_IDCARD}", nvl(c.getTenantIdCard()));
        m.put("${TENANT_PHONE}", nvl(c.getTenantPhone()));
        m.put("${TENANT_ADDRESS}", nvl(c.getTenantAddress()));
        m.put("${HOUSE_ADDRESS}", nvl(c.getHouseFullAddress()));
        m.put("${HOUSE_AREA}", c.getHouseArea() == null ? "" : c.getHouseArea() + "㎡");

        // 租赁字段
        m.put("${RENT_START_DATE}", c.getRentStartDate() == null ? "" : c.getRentStartDate().toString());
        m.put("${RENT_END_DATE}", c.getRentEndDate() == null ? "" : c.getRentEndDate().toString());
        m.put("${RENT_MONTHS}", c.getRentMonths() == null ? "" : String.valueOf(c.getRentMonths()));
        m.put("${RENT_AMOUNT}", toMoney(c.getRentAmount()));

        // 买卖字段
        m.put("${SALE_PRICE}", toMoney(c.getSalePrice()));
        return m;
    }

    private void replaceInDocument(XWPFDocument doc, Map<String, String> vars) {
        for (XWPFParagraph p : doc.getParagraphs()) {
            replaceInParagraph(p, vars);
        }
        for (XWPFTable table : doc.getTables()) {
            table.getRows().forEach(r -> r.getTableCells().forEach(cell ->
                    cell.getParagraphs().forEach(p -> replaceInParagraph(p, vars))
            ));
        }
    }

    private void replaceInParagraph(XWPFParagraph p, Map<String, String> vars) {
        String text = p.getText();
        if (text == null || text.isEmpty()) {
            return;
        }
        boolean hit = false;
        for (String k : vars.keySet()) {
            if (text.contains(k)) {
                hit = true;
                text = text.replace(k, vars.get(k));
            }
        }
        if (!hit) {
            return;
        }
        // 统一重建 runs，保证跨 run 的占位符也能替换（会牺牲部分样式）
        int runCount = p.getRuns() == null ? 0 : p.getRuns().size();
        for (int i = runCount - 1; i >= 0; i--) {
            p.removeRun(i);
        }
        XWPFRun run = p.createRun();
        run.setText(text, 0);
    }

    private byte[] toBytes(XWPFDocument doc) throws Exception {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            doc.write(out);
            return out.toByteArray();
        }
    }

    private byte[] generateSimpleDocx(Contract c) {
        try (XWPFDocument doc = new XWPFDocument()) {
            addLine(doc, "合同编号：" + nvl(c.getContractNo()));
            addLine(doc, "合同类型：" + (c.getContractType() != null && c.getContractType() == 2 ? "房屋买卖合同" : "房屋租赁合同"));
            addLine(doc, "");
            addLine(doc, "甲方（房东）：");
            addLine(doc, "  姓名：" + nvl(c.getLandlordName()));
            addLine(doc, "  身份证号：" + nvl(c.getLandlordIdCard()));
            addLine(doc, "  联系电话：" + nvl(c.getLandlordPhone()));
            addLine(doc, "  联系地址：" + nvl(c.getLandlordAddress()));
            addLine(doc, "");
            addLine(doc, "乙方（租客/买家）：");
            addLine(doc, "  姓名：" + nvl(c.getTenantName()));
            addLine(doc, "  身份证号：" + nvl(c.getTenantIdCard()));
            addLine(doc, "  联系电话：" + nvl(c.getTenantPhone()));
            addLine(doc, "  联系地址：" + nvl(c.getTenantAddress()));
            addLine(doc, "");
            addLine(doc, "房屋信息：");
            addLine(doc, "  地址：" + nvl(c.getHouseFullAddress()));
            addLine(doc, "  面积：" + (c.getHouseArea() == null ? "-" : c.getHouseArea() + "㎡"));
            addLine(doc, "");
            if (c.getContractType() != null && c.getContractType() == 1) {
                addLine(doc, "租赁信息：");
                addLine(doc, "  开始日期：" + (c.getRentStartDate() == null ? "-" : c.getRentStartDate()));
                addLine(doc, "  结束日期：" + (c.getRentEndDate() == null ? "-" : c.getRentEndDate()));
                addLine(doc, "  租赁时间（月）：" + (c.getRentMonths() == null ? "-" : c.getRentMonths()));
                addLine(doc, "  租金总额：" + toMoney(c.getRentAmount()));
            } else {
                addLine(doc, "成交信息：");
                addLine(doc, "  成交价：" + toMoney(c.getSalePrice()));
            }
            return toBytes(doc);
        } catch (Exception e) {
            // 极端情况下（POI 运行异常）返回一个可读文本，避免接口 500
            return ("Contract: " + nvl(c.getContractNo())).getBytes(StandardCharsets.UTF_8);
        }
    }

    private void addLine(XWPFDocument doc, String text) {
        XWPFParagraph p = doc.createParagraph();
        XWPFRun r = p.createRun();
        r.setText(text);
    }

    private String nvl(String s) {
        return s == null ? "" : s;
    }

    private String toMoney(BigDecimal v) {
        return v == null ? "" : v.stripTrailingZeros().toPlainString();
    }
}

