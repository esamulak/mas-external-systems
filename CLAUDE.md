# mas-external-systems

## What it is

Simulators of the external systems that the MAS application communicates with, for the DEV and STAGE environments.

## Tech stack

- Java
- Gradle
- Spring Boot
- HiveMQ MQTT Client

## Project structure

```
<system>-simulator/                           # one Gradle module and one image per external system
└── src/main/java/pl/es8it/<system>/simulator/
    ├── stub/                                 # stubs and their handling
    └── web/                                  # REST API to manage stubs
```

## Code style

- Keep simulators generic: behaviour comes from stubs set by configuration or the REST API, not from code per operation.
- Keep the code minimal: no unit tests, no code the simulator does not need.
- Configure under `simulator.*`, with env vars for external systems.
- Build the image from the prebuilt `bootJar` with the module's `Dockerfile`.
- Don't write comments.
- Don't concatenate strings with `+`.

## Key commands

```bash
./gradlew build
docker build -t <system>-simulator <system>-simulator
```

## Workflow

Stop at every step for approval.

1. Propose the solution of the next step.
2. After approval, implement it.
3. Propose a commit message; after approval, commit.

## Git

- Commit messages follow `[<ticket>] <short description>`.
- Never commit without an approved commit message.
- Never push.
