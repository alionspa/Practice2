pipeline {
    agent any

    environment {
        APP_DIR   = '/opt/practice2'
        JAR_FILE  = 'Practice2-1.0-SNAPSHOT.jar'
        DATA_TYPE = 'int'
        // Розкоментуйте рядок нижче, якщо додали токен SonarQube до Credentials Jenkins
        SONAR_TOKEN = credentials('sonar-token')
    }

    stages {
        stage('Checkout main') {
            steps {
                checkout scm
            }
        }

        stage('Build, Test & Package Fat-JAR') {
            steps {
                // Збирає проєкт, запускає JUnit-тести, формує звіт JaCoCo та Fat-JAR
                sh 'mvn clean package'
            }
        }

        /*
        // Розкоментуйте цей етап, якщо хочете автоматично надсилати звіт до SonarCloud під час мержу
        stage('SonarQube Cloud Analysis') {
            steps {
                sh 'mvn sonar:sonar -Dsonar.token=${SONAR_TOKEN}'
            }
        }
        */

        stage('Deploy & Run on EC2') {
            steps {
                sh '''
                    mkdir -p ${APP_DIR}
                    # Копіюємо саме Fat-JAR (виключаючи original-*.jar)
                    cp target/${JAR_FILE} ${APP_DIR}/${JAR_FILE}

                    # Зупиняємо попередній процес, якщо застосунок працював у фоні
                    pkill -f "${JAR_FILE}" || true

                    # Запускаємо консольну програму на EC2 та зберігаємо вивід у лог
                    BUILD_ID=dontKillMe java -DDATA_TYPE=${DATA_TYPE} -jar ${APP_DIR}/${JAR_FILE} | tee ${APP_DIR}/output.log
                '''
            }
        }
    }

    post {
            always {
                // Додає фото Чака Норріса та випадковий факт у консоль і на сторінку збірки
                chuckNorris()
        success {
            echo 'Збірку Practice2 та запуск на EC2 успішно завершено!'
        }
        failure {
            echo 'Помилка на одному з етапів пайплайну. Перевірте Console Output.'
        }
    }
}