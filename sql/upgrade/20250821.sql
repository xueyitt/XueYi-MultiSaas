# USE `xy-cloud`;

alter table sys_menu
    add meta_info json null comment '路由Meta配置' after icon;
alter table sys_menu
    add version varchar(5) default '' null comment '版本号' after is_default;