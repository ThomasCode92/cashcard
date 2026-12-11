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

To analyze the code quality and identify potential issues, the project
uses [SonarQube](https://www.sonarqube.org/). You can run a SonarQube analysis
using the following command:

```shell
./gradlew build sonar
```

`sonar` analyzes compiled bytecode but does not depend on the compilation
tasks. Running `./gradlew sonar` on its own therefore analyzes whatever is
already in `build/` (nothing on a fresh checkout), so include `build` in the
same invocation.

### SonarQube Setup

#### Secret Token Configuration

Set the `SONAR_TOKEN` environment variable to your SonarQube token. You can
generate a token in your SonarQube account settings. For example, you can set
the environment variable in your terminal like this:

```shell
export SONAR_TOKEN=your-sonarqube-token   # for bash / zsh
set -gx SONAR_TOKEN your-sonarqube-token  # for fish
```

#### Host URL Configuration

The SonarQube server URL needs to be configured in the global
`~/.gradle/gradle.properties` file. The Gradle scanner reads its properties as
system properties, so the key must be prefixed with `systemProp.`:

```properties
systemProp.sonar.host.url=https://your-sonarqube-server.com
```

Without the prefix the scanner ignores the URL and falls back to SonarQube
Cloud, which fails with `You must define the following mandatory properties:
sonar.organization`. Self-hosted SonarQube builds do not use that property.

The project key and display name are configured per project in `build.gradle`:

```groovy
sonar {
    properties {
        property 'sonar.projectKey', 'cashcard'
        property 'sonar.projectName', 'Cashcard'
    }
}
```

## ⚙️ Pipeline

The [CI workflow](../.github/workflows/ci.yml) runs on pull requests and can
also be started manually from the GitHub Actions tab.

```mermaid
flowchart LR
    start["Pull request or manual run"] --> lint["Lint<br/>Spotless formatting check"]
    start --> test["Test<br />Run tests and coverage"]
    test -->|Compiled classes and coverage| sonar["SonarQube<br />Analysis and quality gate"]
    lint -->|Passed| build["Build application"]
    sonar -->|Quality gate passed| build
```

### SonarQube CI Configuration

In the repository's **Settings → Secrets and variables → Actions**, configure:

| Type   | Name             | Description                                                                                                                                               |
|--------|------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------|
| Secret | `SONAR_TOKEN`    | A SonarQube token with permission to analyze the `cashcard` project.                                                                                      |
| Secret | `SONAR_HOST_URL` | The public URL of the self-hosted SonarQube server, for example `https://sonarqube.example.com`. The server must be reachable from GitHub-hosted runners. |

### Test Pipeline Locally

To test the pipeline locally, install [act](https://github.com/nektos/act)
and start Docker. Run the following commands from the repository root.

```shell
export DOCKER_HOST=$(docker context inspect --format '{{.Endpoints.docker.Host}}')
act pull_request \
  --network bridge \
  --secret-file .secrets \
  --artifact-server-path $PWD/.artifacts
```

#### Using Docker Desktop

The `--network bridge` is only needed when using Docker Desktop. Although Docker
defaults to bridge networking, act defaults to host networking.
`--network bridge` overrides act's default so Docker Desktop containers can
reach act's artifact server on the host's network address.