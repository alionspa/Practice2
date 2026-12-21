pipeline {
    agent any

    environment {
        APP_DIR     = '/var/lib/jenkins/practice2'
        JAR_FILE    = 'Practice2-1.0-SNAPSHOT.jar'
        DATA_TYPE   = 'int'
        SONAR_TOKEN = credentials('sonar-token')
    }

    stages {
        stage('Build, Test & Package Fat-JAR') {
            steps {
                sh 'chmod +x mvnw && ./mvnw clean package'
            }
        }

        stage('SonarQube Cloud Analysis') {
            steps {
                sh './mvnw sonar:sonar'
            }
        }

        stage('Deploy & Run on EC2') {
            steps {
                sh '''#!/bin/bash
                    set -e
                    set -o pipefail

                    mkdir -p "${APP_DIR}"
                    cp "target/${JAR_FILE}" "${APP_DIR}/${JAR_FILE}"

                    pkill -f "[${JAR_FILE:0:1}]${JAR_FILE:1}" || true

                    java -DDATA_TYPE="${DATA_TYPE}" -jar "${APP_DIR}/${JAR_FILE}" | tee "${APP_DIR}/output.log"
                '''
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml'
            chuckNorris()
        }
        success {
            echo 'Збірку Practice2 та запуск на EC2 успішно завершено!'
        }
        failure {
            echo 'Помилка на одному з етапів пайплайну. Перевірте Console Output.'
        }
    }
}
