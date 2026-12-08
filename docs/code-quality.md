# ✨ Code Quality

## 🧹 Spotless

To ensure code quality and consistency, the project
uses [Spotless](https://github.com/diffplug/spotless) for code formatting. The
following commands can be used to check and apply formatting:

```shell
./gradlew spotlessCheck   # Check for formatting issues
./gradlew spotlessApply   # Apply formatting fixes
```

To automatically format staged files before committing, you can set up a
pre-commit hook by running the following commands in your terminal:

```shell
chmod +x scripts/format-staged.sh .githooks/pre-commit
git config core.hooksPath .githooks
```

## 🔍 SonarQube

_coming soon_

## ⚙️ Pipeline

_coming soon_
