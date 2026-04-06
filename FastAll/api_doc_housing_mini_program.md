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
      "col_viode": " `http://124.223.43.124:9000/fast-data/0e03717318e44cc2b256e9278850be32.mp4` ",
      "col_image": " `https://fast-data-1259261503.cos.ap-guangzhou.myqcloud.com/d5973aa6dc7c41a9b6ec1d3c1c67c59b.jpg` ",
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
    "col_viode": " `http://124.223.43.124:9000/fast-data/0e03717318e44cc2b256e9278850be32.mp4` ",
    "col_image": " `https://fast-data-1259261503.cos.ap-guangzhou.myqcloud.com/d5973aa6dc7c41a9b6ec1d3c1c67c59b.jpg` ",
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
  "col_viode": " `http://124.223.43.124:9000/fast-data/0e03717318e44cc2b256e9278850be32.mp4` ",
  "col_image": " `https://fast-data-1259261503.cos.ap-guangzhou.myqcloud.com/d5973aa6dc7c41a9b6ec1d3c1c67c59b.jpg` ",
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
  "col_viode": " `http://124.223.43.124:9000/fast-data/0e03717318e44cc2b256e9278850be32.mp4` ",
  "col_image": " `https://fast-data-1259261503.cos.ap-guangzhou.myqcloud.com/d5973aa6dc7c41a9b6ec1d3c1c67c59b.jpg` ",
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
| col_viode | String | 视频链接 |
| col_image | String | 图片链接 |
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