// Jenkins pipeline for the UniConnect automation framework.
// Runs on a Unix-like agent (Linux / WSL / Docker). See docs/JENKINS.md for Windows notes.
pipeline {
    agent any

    parameters {
        choice(name: 'BROWSER', choices: ['chrome', 'edge', 'firefox'], description: 'Browser used for the run')
        string(name: 'BASE_URL', defaultValue: 'http://127.0.0.1:5173', description: 'URL of the app under test')
        string(name: 'TAGS', defaultValue: '', description: 'Cucumber tag filter, e.g. @smoke or @UC-M-025. Empty = all cases')
        string(name: 'APP_DIR', defaultValue: '', description: 'Absolute path of the UniComnect_test folder if Jenkins should start the app itself. Empty = the app is already running')
    }

    options {
        timestamps()
        timeout(time: 45, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Start app (QA fixture)') {
            when { expression { params.APP_DIR?.trim() } }
            steps {
                sh '''
                    cd "$APP_DIR"
                    npm ci
                    npm run setup
                    nohup npm run dev:qa > qa.log 2>&1 &
                    # The QA fixture serves the API on 127.0.0.1:3000 and the web application on
                    # 127.0.0.1:5173, and the dev server proxies /api to the API. The health check
                    # therefore goes through BASE_URL, so it follows the application address.
                    for i in $(seq 1 90); do
                        if curl -s "$BASE_URL/api/health" | grep -q ok; then
                            echo "QA app is up"
                            exit 0
                        fi
                        sleep 1
                    done
                    echo "QA app did not start in 90 seconds"
                    exit 1
                '''
            }
        }

        stage('Run tests') {
            steps {
                sh '''
                    mvn -B test -Dbrowser="$BROWSER" -DbaseUrl="$BASE_URL" -Dtags="$TAGS"
                '''
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
            archiveArtifacts artifacts: 'target/reports/**', allowEmptyArchive: true
            sh 'pkill -f manage.mjs || true'
            sh 'pkill -f vite || true'
        }
    }
}
