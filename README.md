# 基于SpringBoot+Vue的临期食品监管平台设计

**项目编号** `A-057`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-057，基于SpringBoot+Vue的临期食品监管平台设计」。具体材料以回复为准。

## 项目简介

基于Spring Boot和MySQL的临期食品监管平台，采用前后端分离架构（Spring Boot + MyBatis + MySQL + Vue3 + Element Plus），面向监管部门、食品企业、商户、消费者等多角色用户，实现临期食品全流程数字化监管。

**功能范围覆盖**　食品分类与信息、库存批次管理、临期自动预警、临期处理记录、监管检查记录、整改通知与审核。

#### 适用角色

- **管理员(admin)**　系统管理员，拥有全部权限，负责系统管理、用户管理、菜单管理、角色管理等。
- **监管人员(supervisor)**　监管部门工作人员，负责监管记录、数据统计、公告发布等。
- **食品企业(enterprise)**　食品生产/供应企业，负责食品信息管理、库存管理、处理记录填报等。
- **商户(merchant)**　食品销售商户，负责门店库存、临期预警处理、查看监管检查等。
- **消费者(consumer)**　普通消费者，可查询食品信息、提交投诉反馈等。

#### 核心功能

**系统管理模块（管理员）**

- **用户管理**　用户列表（分页）、新增/编辑/删除用户、分配角色、重置密码。
- **角色管理**　角色列表（分页）、新增/编辑/删除角色、为角色分配菜单权限。
- **菜单管理**　菜单树形展示、新增/编辑/删除菜单（隐藏菜单管理自身选项）。
- **公告管理**　公告列表（分页）、发布/编辑/删除公告。

**食品信息管理模块（管理员/监管人员/企业）**

- **食品分类管理**　分类列表（分页）、新增/编辑/删除分类、分类图片上传。
- **食品信息管理**　食品列表（分页）、新增/编辑/删除食品、食品图片上传、搜索筛选（按名称/分类/状态）。

- **库存列表**　库存分页列表、搜索筛选。

**临期预警模块（企业/商户/监管人员）**

- **临期食品预警列表**　自动识别临期食品、按预警等级分类（即将过期/临期/已过期）。
- **预警处理**　处理临期食品（打折/下架/销毁等）、记录处理方式。

**监管检查模块（监管人员）**

- **监管记录管理**　检查记录列表（分页）、新增/编辑/删除检查记录。
- **整改跟踪**　整改通知发送、整改状态跟踪。

**处理记录模块（企业/商户）**

- **处理记录列表**　分页展示食品处理记录。
- **填报处理记录**　新增处理记录（处理方式、数量、处理日期）。

**投诉反馈模块（消费者/监管人员）**

- **消费者投诉**　提交投诉、上传凭证图片、查看投诉状态。
- **投诉处理**　监管人员查看投诉列表、处理投诉、回复反馈。

**公告通知模块**

- **公告列表**　所有用户可查看公告。
- **公告详情**　查看公告详细内容。

- **展示列**　投诉标题 / 投诉内容 / 凭证图片 / 投诉类型 / 状态: 0-待处理 1-处理中 2-已处理 3-已驳回 / 处理回复 / 投诉人ID / 处理人ID。

- **展示列**　食品ID / 批次号 / 库存数量 / 生产日期 / 过期日期 / 预警天数 / 预警状态: 0-正常 1-临期 2-已过期 / 所属用户ID(企业/商户)。

该模块的接口由框架路由直接映射到处理函数，核心逻辑集中在服务端对数据表的读写与参数校验上。请求参数与返回结构遵循第 2 章 3.4 节的统一约定。

- **索引**　主键与常用查询字段（如 sys_menu、sys_role、sys_role_menu）建立索引，13 张表带显式索引定义。

#### 系统设计

配色专业商业化（避免紫色橙色）。

请求自上而下穿过各层，返回值再自下而上封装。跨域、登录态校验等横切逻辑放在拦截器 / 中间件中统一处理，避免在每个接口里重复编写。

## 界面截图

[![演示视频 00:02](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-057/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-057/01.jpg)
[![项目界面 2](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-057/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-057/02.jpg)

[![项目界面 3](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-057/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-057/03.jpg)
[![项目界面 4](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-057/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-057/04.jpg)

[![项目界面 5](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-057/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-057/05.jpg)
[![项目界面 6](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-057/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-057/06.jpg)

[![项目界面 7](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-057/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-057/07.jpg)
[![项目界面 8](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-057/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-057/08.jpg)

[![项目界面 9](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-057/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-057/09.jpg)
[![项目界面 10](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-057/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-057/10.jpg)

图片来自项目原始截图、演示视频截帧。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-057」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
