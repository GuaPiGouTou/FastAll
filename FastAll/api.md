# 房源小程序 API 文档

## 1. 接口概览

| 接口名称 | 路径 | 方法 | 功能描述 |
|---------|------|------|----------|
| 获取房源列表 | /api/v1/tb_housing_listings/list | GET | 获取所有房源信息列表 |
| 获取房源详情 | /api/v1/tb_housing_listings/detail | GET | 根据 ID 获取单个房源详情 |
| 新增房源 | /api/v1/tb_housing_listings/add | POST | 创建新的房源信息 |
| 更新房源 | /api/v1/tb_housing_listings/update | PUT | 更新现有房源信息 |
| 删除房源 | /api/v1/tb_housing_listings/delete | DELETE | 删除指定房源信息 |

## 2. 详细接口文档

### 2.1 获取房源列表

**接口路径**: `/api/v1/tb_housing_listings/list`
**请求方法**: GET
**鉴权方式**: PUBLIC

**请求参数**:
| 参数名 | 类型 | 必传 | 描述 |
|--------|------|------|------|
| col_title | String | 否 | 房源标题 |
| col_house | String | 否 | 房屋编号 |
| col_unit | String | 否 | 单元号 |
| col_layout | String | 否 | 户型 |
| col_price | Number | 否 | 价格 |
| col_floor | String | 否 | 楼层 |
| col_phone | String | 否 | 联系电话 |
| col_state | Number | 否 | 状态 |
| current | Number | 否 | 当前页码 |
| pageSize | Number | 否 | 每页条数 |

**响应格式**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": [
    {
      "col_title": "康宁家园单身公寓",
      "col_house": "8-102",
      "col_unit": "1",
      "col_layout": "独立厨卫",
      "col_price": 1100.00,
      "col_floor": "8",
      "col_latitudeandlongitude": null,
      "col_viode": [
        "http://124.223.43.124:9000/fast-data/0e03717318e44cc2b256e9278850be32.mp4"
      ],
      "col_image": [
        "https://fast-data-1259261503.cos.ap-guangzhou.myqcloud.com/d5973aa6dc7c41a9b6ec1d3c1c67c59b.jpg"
      ],
      "col_phone": "18561769110",
      "created_at": "2026-04-02T23:11:20",
      "updated_at": "2026-04-03T14:57:55",
      "created_by": "admin",
      "col_precautions": null,
      "col_state": 1,
      "col_area": null
    }
  ]
}
```

### 2.2 获取房源详情

**接口路径**: `/api/v1/tb_housing_listings/detail`
**请求方法**: GET
**鉴权方式**: PUBLIC

**请求参数**:
| 参数名 | 类型 | 必传 | 描述 |
|--------|------|------|------|
| id | Number | 是 | 房源 ID |

**响应格式**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "id": 1,
    "col_title": "康宁家园单身公寓",
    "col_house": "8-102",
    "col_unit": "1",
    "col_layout": "独立厨卫",
    "col_price": 1100.00,
    "col_floor": "8",
    "col_latitudeandlongitude": null,
    "col_viode": [
      "http://124.223.43.124:9000/fast-data/0e03717318e44cc2b256e9278850be32.mp4"
    ],
    "col_image": [
      "https://fast-data-1259261503.cos.ap-guangzhou.myqcloud.com/d5973aa6dc7c41a9b6ec1d3c1c67c59b.jpg"
    ],
    "col_phone": "18561769110",
    "created_at": "2026-04-02T23:11:20",
    "updated_at": "2026-04-03T14:57:55",
    "created_by": "admin",
    "col_precautions": null,
    "col_state": 1,
    "col_area": null
  }
}
```

### 2.3 新增房源

**接口路径**: `/api/v1/tb_housing_listings/add`
**请求方法**: POST
**鉴权方式**: NONE

**请求体**:
```json
{
  "col_title": "康宁家园单身公寓",
  "col_house": "8-102",
  "col_unit": "1",
  "col_layout": "独立厨卫",
  "col_price": 1100.00,
  "col_floor": "8",
  "col_viode": [
    "http://124.223.43.124:9000/fast-data/0e03717318e44cc2b256e9278850be32.mp4"
  ],
  "col_image": [
    "https://fast-data-1259261503.cos.ap-guangzhou.myqcloud.com/d5973aa6dc7c41a9b6ec1d3c1c67c59b.jpg"
  ],
  "col_phone": "18561769110",
  "col_precautions": null,
  "col_state": 1,
  "col_area": null
}
```

**响应格式**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": 1
}
```

### 2.4 更新房源

**接口路径**: `/api/v1/tb_housing_listings/update`
**请求方法**: PUT
**鉴权方式**: NONE

**请求体**:
```json
{
  "id": 1,
  "col_title": "康宁家园单身公寓（更新）",
  "col_house": "8-102",
  "col_unit": "1",
  "col_layout": "独立厨卫",
  "col_price": 1200.00,
  "col_floor": "8",
  "col_viode": [
    "http://124.223.43.124:9000/fast-data/0e03717318e44cc2b256e9278850be32.mp4"
  ],
  "col_image": [
    "https://fast-data-1259261503.cos.ap-guangzhou.myqcloud.com/d5973aa6dc7c41a9b6ec1d3c1c67c59b.jpg"
  ],
  "col_phone": "18561769110",
  "col_precautions": null,
  "col_state": 1,
  "col_area": null
}
```

**响应格式**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": 1
}
```

### 2.5 删除房源

**接口路径**: `/api/v1/tb_housing_listings/delete`
**请求方法**: DELETE
**鉴权方式**: NONE

**请求参数**:
| 参数名 | 类型 | 必传 | 描述 |
|--------|------|------|------|
| id | Number | 是 | 房源 ID |

**响应格式**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": 1
}
```

## 3. 字段说明

| 字段名 | 类型 | 描述 |
|--------|------|------|
| id | Number | 房源 ID |
| col_title | String | 房源标题 |
| col_house | String | 房屋编号 |
| col_unit | String | 单元号 |
| col_layout | String | 户型 |
| col_price | Number | 价格 |
| col_floor | String | 楼层 |
| col_latitudeandlongitude | String | 经纬度 |
| col_viode | Array | 视频链接数组 |
| col_image | Array | 图片链接数组 |
| col_phone | String | 联系电话 |
| created_at | String | 创建时间 |
| updated_at | String | 更新时间 |
| created_by | String | 创建人 |
| col_precautions | String | 注意事项 |
| col_state | Number | 状态 |
| col_area | String | 面积 |

## 4. 状态码说明

| 状态码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 500 | 服务器内部错误 |

## 5. 调用示例

### 5.1 获取房源列表
```bash
curl "http://localhost:8081/api/dynamic/api/v1/tb_housing_listings/list?col_state=1"
```

### 5.2 获取房源详情
```bash
curl "http://localhost:8081/api/dynamic/api/v1/tb_housing_listings/detail?id=1"
```

### 5.3 新增房源
```bash
curl -X POST "http://localhost:8081/api/dynamic/api/v1/tb_housing_listings/add" \
  -H "Content-Type: application/json" \
  -d '{"col_title": "新房源", "col_house": "1-101", "col_price": 1500}'
```

### 5.4 更新房源
```bash
curl -X PUT "http://localhost:8081/api/dynamic/api/v1/tb_housing_listings/update" \
  -H "Content-Type: application/json" \
  -d '{"id": 1, "col_price": 1600}'
```

### 5.5 删除房源
```bash
curl -X DELETE "http://localhost:8081/api/dynamic/api/v1/tb_housing_listings/delete?id=1"
```

---

## 6. 应用管理接口

### 6.1 接口概览

| 接口名称 | 路径 | 方法 | 功能描述 |
|---------|------|------|----------|
| 获取应用列表 | /api/app | GET | 分页获取应用列表 |
| 获取应用详情 | /api/app/{id} | GET | 根据ID获取单个应用详情 |
| 新增应用 | /api/app | POST | 创建新的应用 |
| 更新应用 | /api/app | PUT | 更新现有应用信息 |
| 删除应用 | /api/app/{id} | DELETE | 删除指定应用 |
| 获取应用Token | /api/app/token | POST | 获取应用访问凭证 |

### 6.2 获取应用列表

**接口路径**: `/api/app`
**请求方法**: GET

**请求参数**:
| 参数名 | 类型 | 必传 | 描述 |
|--------|------|------|------|
| pageNum | Long | 是 | 当前页码 |
| pageSize | Long | 是 | 每页条数 |
| keyword | String | 否 | 搜索关键词 |
| status | Long | 否 | 状态：0-停用，1-运行中 |

**响应格式**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "appName": "房源管理应用",
        "appKey": "housing_app_001",
        "appSecret": "******",
        "description": "房源管理系统专用应用",
        "groupId": 1,
        "iconColor": "#667eea",
        "status": 1,
        "createdTime": "2026-05-01 10:00:00",
        "updatedTime": "2026-05-01 10:00:00"
      }
    ],
    "total": 10,
    "current": 1,
    "size": 10
  }
}
```

### 6.3 获取应用详情

**接口路径**: `/api/app/{id}`
**请求方法**: GET

**路径参数**:
| 参数名 | 类型 | 必传 | 描述 |
|--------|------|------|------|
| id | Long | 是 | 应用ID |

**响应格式**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "id": 1,
    "appName": "房源管理应用",
    "appKey": "housing_app_001",
    "appSecret": "housing_secret_xxx",
    "description": "房源管理系统专用应用",
    "groupId": 1,
    "iconColor": "#667eea",
    "status": 1,
    "createdTime": "2026-05-01 10:00:00",
    "updatedTime": "2026-05-01 10:00:00"
  }
}
```

### 6.4 新增应用

**接口路径**: `/api/app`
**请求方法**: POST

**请求体**:
```json
{
  "appName": "房源管理应用",
  "description": "房源管理系统专用应用",
  "groupIds": [1, 2]
}
```

**响应格式**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "appId": 1,
    "appKey": "APP3F8A2B1C",
    "appSecret": "a1b2c3d4e5f6g7h8..."
  }
}
```

> **注意**: `appKey` 和 `appSecret` 由后端自动生成，`appSecret` 仅在此次响应中返回明文，后续无法再次获取。

### 6.5 更新应用

**接口路径**: `/api/app`
**请求方法**: PUT

**请求体**:
```json
{
  "id": 1,
  "appName": "房源管理应用（更新）",
  "description": "更新后的应用描述",
  "status": 1
}
```

**响应格式**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": "更新成功"
}
```

### 6.6 删除应用

**接口路径**: `/api/app/{id}`
**请求方法**: DELETE

**路径参数**:
| 参数名 | 类型 | 必传 | 描述 |
|--------|------|------|------|
| id | Long | 是 | 应用ID |

**响应格式**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": "删除成功"
}
```

### 6.7 获取应用Token

**接口路径**: `/api/app/token`
**请求方法**: POST

**请求体**:
```json
{
  "appKey": "housing_app_001",
  "appSecret": "housing_secret_xxx"
}
```

**响应格式**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIs...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIs...",
    "expiresIn": 7200,
    "refreshExpiresIn": 2592000
  }
}
```

## 7. 应用字段说明

### 7.1 应用表（sys_app）

| 字段名 | 类型 | 描述 |
|--------|------|------|
| id | Long | 主键ID |
| appName | String | 应用名称 |
| appKey | String | 应用标识（AppKey，公开） |
| appSecret | String | 应用密钥（加密存储） |
| description | String | 应用描述 |
| groupId | Long | 绑定的数据表组ID |
| iconColor | String | 图标颜色，默认 #667eea |
| status | Integer | 状态：0-停用，1-运行中 |
| config | Object | 扩展配置JSON |
| createdBy | Long | 创建人ID |
| createdTime | LocalDateTime | 创建时间 |
| updatedBy | Long | 更新人ID |
| updatedTime | LocalDateTime | 更新时间 |
| deleted | Integer | 逻辑删除：0-未删除，1-已删除 |

## 9. 调用示例

### 9.1 获取应用列表
```bash
curl "http://localhost:8081/api/app?pageNum=1&pageSize=10&status=1"
```

### 9.2 获取应用详情
```bash
curl "http://localhost:8081/api/app/1"
```

### 9.3 新增应用
```bash
curl -X POST "http://localhost:8081/api/app" \
  -H "Content-Type: application/json" \
  -d '{"appName": "新应用", "description": "应用描述", "groupIds": [1, 2]}'
```

### 9.4 更新应用
```bash
curl -X PUT "http://localhost:8081/api/app" \
  -H "Content-Type: application/json" \
  -d '{"id": 1, "appName": "更新后的应用", "description": "新描述"}'
```

### 9.5 删除应用
```bash
curl -X DELETE "http://localhost:8081/api/app/1"
```

### 9.6 获取应用Token
```bash
curl -X POST "http://localhost:8081/api/app/token" \
  -H "Content-Type: application/json" \
  -d '{"appKey": "housing_app_001", "appSecret": "housing_secret_xxx"}'
```
