# Continuous integration with Jenkins

Goal: run the automation suite automatically on every build and keep the Cucumber report as build evidence.

## Requirements on the Jenkins agent

| Component | Purpose |
|---|---|
| Jenkins (LTS) | Runs the builds |
| JDK 11 or newer | Required by Maven and the suite |
| Maven 3.9 or newer | Executes `mvn test` |
| Node.js 18 or newer | Starts the application under test |
| Chrome, Edge or Firefox | Browser used by the suite |
| Git | Jenkins checks out the repository |

## Choosing a pipeline definition

| File | Use when |
|---|---|
| `Jenkinsfile` | The agent runs Linux, WSL or Docker (uses `sh` steps) |
| `Jenkinsfile.windows` | The agent runs on Windows (uses `bat` steps) |

On a Windows agent, no WSL or Docker installation is required when `Jenkinsfile.windows` is used.

## Windows agent, step by step

1. Install Jenkins for Windows (LTS) and open `http://localhost:8080`. Use the initial administrator password shown by the installer or stored in `secrets/initialAdminPassword`, then install the suggested plugins.
2. Install the tools on the agent machine: JDK 11+, Maven 3.9+, Node.js 18+, Git, and at least one supported browser. Make sure `java`, `mvn`, `node` and `npm` work from a new command prompt.
3. In Jenkins, open **Manage Jenkins**, **Tools**, and confirm that a JDK and a Maven installation are defined, or that both are available on the system `PATH`.
4. Create the job: **New Item**, name it `uniconnect-automation`, type **Pipeline**, then **OK**.
5. In the job configuration, section **Pipeline**:
   - Definition: **Pipeline script from SCM**
   - SCM: **Git**
   - Repository URL: the repository address
   - Branch specifier: `*/main`
   - Script Path: `Jenkinsfile.windows`
6. Save, then run **Build with Parameters** and choose the browser.
7. Open the build: **Console Output** contains the scenario results, **Build Artifacts** contains `target/reports/cucumber-report.html`, and the **Test Result** view shows the JUnit summary.

## Build parameters

| Parameter | Meaning |
|---|---|
| `BROWSER` | `chrome`, `edge` or `firefox` |
| `BASE_URL` | Address of the application under test |
| `TAGS` | Cucumber tag filter, for example `@smoke`; empty runs every scenario |
| `APP_DIR` | Path of the application repository if Jenkins should start it; empty means the application is already running |

## Notes

- The suite reads the QA fixture accounts from `src/test/resources/config.properties` or from `QA_*` environment variables. On the Jenkins agent, provide them as environment variables or as a Jenkins credential bound to `QA_PASSWORD`; never commit the real file.
- When `APP_DIR` is set, the pipeline starts `npm run dev:qa`, waits for the health endpoint, and stops the Node processes at the end of the build.
- The QA fixture serves the API on `http://127.0.0.1:3000` and the web application on `http://127.0.0.1:5173`; the dev server proxies `/api` to the API. The readiness check therefore calls `$BASE_URL/api/health`, so it follows whatever address is configured, and `BASE_URL` must be the address of the web application.
- The first build is slower: Maven downloads dependencies and Selenium Manager downloads the browser driver.
- To run all three browsers in one build, add a stage that loops over `chrome`, `edge` and `firefox` and calls `mvn test -Dbrowser=...` for each. This multiplies the build duration.
- The pipeline definitions have not yet been executed against a live Jenkins instance; they are provided as the CI configuration for the project.
