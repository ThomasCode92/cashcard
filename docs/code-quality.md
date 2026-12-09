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

Or, use an untracked `.secrets` file to keep the token out of Git.

```shell
cp .secrets.example .secrets  # add your token

# in bash / zsh
set -a; . ./.secrets; set +a

# in fish
set -gx SONAR_TOKEN (string split -m1 "=" < .secrets)[2]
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

_coming soon_
