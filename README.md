# Getting Started

## BE
### Setup
- Open the `travel-anywhere-be` as a separate inteliji project
- aa

- Install dependencies using build maven:
  - `maven -> travel-anywhere-be -> lifecycle -> clean, install`

- Add generated sources directory as a source root:
- Click right on `target/generated-sources` -> `Mark Directory as` -> `Generated Sources Root`

- Run the application:
  - Navigate to `TravelAnywhereBeApplication` class and run it.
## UI
### prerequisites

 - BE application running localy

### Setup

- Navigate to the `travel-anywhere-ui` directory
  - ```cd travel-anywhere-ui```

- Install dependencies:
  - ```npm install```

- Run the development server:
  - ```npm run dev ```

## QA
### UI tests

- Run the unit and integration tests:
  - `cd travel-anywhere-ui`
  - `npm install`
  - `npm test`

### System tests

- Start the UI locally with `npm run dev` in `travel-anywhere-ui`.
- Install the Playwright Chromium browser once:
  - `cd travel-anywhere-ui-qa`
  - `mvn exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"`
- Run the browser tests:
  - `mvn test`

The system tests use a dummy ATK and mocked booking API responses; no real token or booking backend is required.
