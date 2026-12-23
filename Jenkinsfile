pipeline {
    agent any

    environment {
        APP_DIR   = '/var/lib/jenkins/practice2'
        JAR_FILE  = 'Practice2-1.0-SNAPSHOT.jar'
        DATA_TYPE = 'int'
    }

    stages {
        stage('Build & Package Fat-JAR') {
            steps {
                // Збираємо актуальний Fat-JAR (тести та SonarQube вже проходять у GitHub Actions)
                sh 'chmod +x mvnw && ./mvnw -B clean package'
            }
        }

        stage('Deploy & Run on EC2') {
            // Деплоїмо лише з основної гілки (або якщо це звичайний Pipeline без гілок)
            when {
                anyOf {
                    branch 'master'
                    branch 'main'
                    expression { return env.BRANCH_NAME == null }
                }
            }
            steps {
                sh '''#!/bin/bash
                    set -e
                    set -o pipefail

                    mkdir -p "${APP_DIR}"
                    cp "target/${JAR_FILE}" "${APP_DIR}/${JAR_FILE}"

                    # Завершуємо завислі копії, не зачіпаючи поточний процес bash
                    pkill -f "[${JAR_FILE:0:1}]${JAR_FILE:1}" || true

                    # Запуск консольної утиліти зі збереженням логу та перевіркою коду повернення Java
                    java -DDATA_TYPE="${DATA_TYPE}" -jar "${APP_DIR}/${JAR_FILE}" | tee "${APP_DIR}/output.log"
                '''
            }
        }
    }

    post {
        always {
            chuckNorris()
        }
        success {
            echo 'Збірку Practice2 та деплой на EC2 успішно завершено!'
        }
        failure {
            echo 'Помилка на одному з етапів CD-пайплайну. Перевірте Console Output.'
        }
    }
}
