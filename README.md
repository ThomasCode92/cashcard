# 💳 CashCard - API for Family Cash Cards

> This application is based on
> the [Building a REST API with Spring Boot](https://spring.academy/courses/building-a-rest-api-with-spring-boot)
> course by Spring Academy. It is a sample application that demonstrates the use
> of Spring Boot to build a REST API start to finish with features like
> authentication, authorization, and data persistence.

## 📋 Prerequisites

- JDK 25, can be installed using [sdkman](https://sdkman.io/)
- Gradle, or use the provided `gradlew` wrapper
- An IDE, preferably IntelliJ IDEA

## 🚀 Running the Application

To run the application locally, use the following command:

```shell
./gradlew bootRun
```

## 🛠️ Local Development Setup

Read this [Code Quality Documentation](docs/code-quality.md) for setting up
Spotless, SonarQube, and the CI pipeline locally.

### 🔐 The `.secrets` file

For local SonarQube and pipeline setup, use an untracked `.secrets` file to keep
the token out of Git. If you do not already have a `.secrets` file, create one
from the example and fill in the required values.

```shell
cp .secrets.example .secrets
```

### 🪝 GitHooks

To automatically format staged files before committing, you can set up a
pre-commit hook by running the following commands in your terminal:

```shell
chmod +x scripts/format-staged.sh .githooks/pre-commit
git config core.hooksPath .githooks
```
