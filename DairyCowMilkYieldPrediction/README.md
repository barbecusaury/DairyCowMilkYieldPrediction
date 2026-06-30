# Dairy Cow Milk Yield Prediction

奶牛产奶量预测系统。项目包含一个 Spring Boot 后端和一个静态前端页面，用于上传奶牛图片、获取预测产奶量、查看最近预测记录和产奶趋势。

## Features

- 奶牛信息管理：查询、创建、更新实际产奶量、删除奶牛记录。
- 图片上传：保存奶牛图片并记录上传时间、尺寸和文件大小。
- 产奶量预测：默认启用 mock AI 服务，便于本地演示；也保留真实 AI HTTP 接口实现。
- 预测记录：查看最近预测记录、按奶牛编号查询历史预测、补录实际产奶量。
- 趋势分析：按奶牛和月份计算、查询和分析产奶趋势。
- 前端展示：静态 HTML/CSS/JavaScript 页面，包含图片预览、亮度/对比度调节、趋势图和记录表格。

## Project Structure

```text
.
├── backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/dairy/prediction/
│       │   ├── config/
│       │   ├── controller/
│       │   ├── dto/
│       │   ├── entity/
│       │   ├── repository/
│       │   └── service/
│       └── resources/
│           ├── application.properties
│           └── schema.sql
├── frontend/
│   ├── index.html
│   ├── css/
│   ├── js/
│   └── styles/
└── docker-compose.yml
```

## Tech Stack

- Frontend: HTML5, CSS3, JavaScript, Fetch API, ECharts
- Backend: Java 11, Spring Boot 2.7.8, Spring Data JPA, Maven
- Database: MySQL 8.x
- AI model: local mock implementation by default; optional external HTTP service

## Requirements

- JDK 11 or later
- Maven 3.6+
- MySQL 8.x, or Docker Desktop for the provided MySQL container
- A local static file server for the frontend, such as VS Code Live Server or `npx http-server`

The project no longer depends on Lombok, so it can compile on newer JDKs without annotation-processor compatibility issues.

## Backend Setup

1. Start MySQL.

   With Docker:

   ```bash
   docker compose up -d
   ```

2. Create and initialize the database.

   ```bash
   mysql -uroot -p123456 < backend/src/main/resources/schema.sql
   ```

3. Check database settings in `backend/src/main/resources/application.properties`.

   Default local settings:

   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/dairy_prediction?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8&allowPublicKeyRetrieval=true&connectTimeout=5000
   spring.datasource.username=root
   spring.datasource.password=123456
   ai.model.mock.enabled=true
   ```

4. Build and run the backend.

   ```bash
   cd backend
   mvn clean package
   java -jar target/prediction-0.0.1-SNAPSHOT.jar
   ```

5. Verify the backend is running.

   ```bash
   curl http://localhost:8080/api/test/ping
   ```

## AI Model Mode

By default, `ai.model.mock.enabled=true`, so predictions are generated locally by `MockAIModelServiceImpl`. This keeps the demo runnable without a separate Python or model service.

To call a real model service:

1. Set `ai.model.mock.enabled=false`.
2. Set `ai.model.url` to a service that accepts multipart form data with an `image` field.
3. Return JSON containing `predicted_milk_yield`, for example:

   ```json
   {
     "predicted_milk_yield": 31.6
   }
   ```

## Frontend Setup

Serve the `frontend` directory with a static server. Example:

```bash
cd frontend
npx http-server . -p 8081
```

Then open `http://localhost:8081`. The frontend expects the backend API at `http://localhost:8080/api`.

## Main API Endpoints

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/test/ping` | Backend health check |
| GET | `/api/cows` | List cows |
| GET | `/api/cows/{cowId}` | Get one cow |
| POST | `/api/cows` | Create or update a cow |
| PUT | `/api/cows/{cowId}/actual-milk-yield` | Update actual milk yield |
| POST | `/api/predict` | Upload image and create prediction |
| GET | `/api/predictions/recent` | Get recent predictions |
| GET | `/api/predictions/cow/{cowId}` | Get predictions by cow |
| PUT | `/api/predictions/{predictionId}/actual-milk-yield` | Update actual milk yield for a prediction |
| POST | `/api/cow-images/upload` | Upload a cow image |
| GET | `/api/cow-images/recent` | Get recent uploaded images |
| GET | `/api/milk-trends/cow/{cowId}` | Get milk yield trends |

## Repository Notes

Generated files, IDE metadata, upload artifacts, local Maven settings and build output are intentionally ignored. Keep source files, SQL scripts and documentation in Git; regenerate `target/` and runtime uploads locally.

## License

No license has been selected yet. Add a license file before publishing if you want to define reuse permissions.
