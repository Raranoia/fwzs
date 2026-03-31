将合同模板放到本目录（classpath 下 `templates/`）：

- `house_rental.docx`：房屋租赁合同模板（合同类型=1）
- `house_sell.docx`：房屋买卖合同模板（合同类型=2）

模板中可使用以下占位符，系统会自动替换为合同数据（建议直接在 Word 中输入这些文本占位符）：

- `${CONTRACT_NO}`

甲方（房东）：
- `${LANDLORD_NAME}`
- `${LANDLORD_IDCARD}`
- `${LANDLORD_PHONE}`
- `${LANDLORD_ADDRESS}`

乙方（租客/买家）：
- `${TENANT_NAME}`
- `${TENANT_IDCARD}`
- `${TENANT_PHONE}`
- `${TENANT_ADDRESS}`

房屋信息：
- `${HOUSE_ADDRESS}`
- `${HOUSE_AREA}`

租赁字段（仅租赁合同使用）：
- `${RENT_START_DATE}`
- `${RENT_END_DATE}`
- `${RENT_MONTHS}`
- `${RENT_AMOUNT}`

买卖字段（仅买卖合同使用）：
- `${SALE_PRICE}`

说明：
- 若模板不存在或读取失败，系统会自动降级生成“简版 docx”，保证下载功能可用。

