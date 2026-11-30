# prezius-validation-scs

Prezius Validation records formal and material examinations of precious-metal control order positions at the Swiss Federal Office for Customs and Border Security. It connects examination results, complaints and certificates to the related order workflow.

## Features

- Record formal and material examination results.
- Maintain validation status, complaints and contested piece counts.
- Track uploaded certificates for validation workflows.

## Build and usage

Use Java 25, Maven and Node.js 22 with npm. Run `mvn verify` from the repository root to build and test the modules. The Angular application is in `prezius-validation-ui`; its `package.json` provides build, test and development-server commands.

Builds require access to the configured artifact repositories. Configure database, messaging, authentication and connected order and document services before starting the executable backend JAR. The published source does not include a complete deployment environment.

## Contributions

This repository is published for transparency. We do not accept contributions from the public. See [CONTRIBUTING.md](CONTRIBUTING.md) for the contribution policy.

## License

Licensed under the [Apache License 2.0](LICENSE).
See [third-party licenses](THIRD-PARTY-LICENSES.md) for dependency notices.
