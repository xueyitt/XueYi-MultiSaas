USE
`xy-cloud`;

ALTER TABLE te_tenant
    ADD COLUMN secret_key VARCHAR(100) NOT NULL DEFAULT '' COMMENT '加密密钥' AFTER logo,
    ADD COLUMN address VARCHAR(200) NULL COMMENT '定位地址' AFTER secret_key,
    ADD COLUMN longitude DOUBLE NULL COMMENT '经纬度坐标 - 经度' AFTER address,
    ADD COLUMN latitude DOUBLE NULL COMMENT '经纬度坐标 - 纬度' AFTER longitude;