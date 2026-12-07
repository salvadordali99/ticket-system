pipeline {
    agent any

    parameters {
        choice(
            name: 'APP_ENV',
            choices: ['dev', 'test'],
            description: 'Select application environment'
        )
    }

    environment {
        PATH = "/opt/homebrew/bin:${env.PATH}"
    }

    stages {
        stage('Build') {
            steps {
                sh 'mvn compile'
            }
        }

        stage('Static Analysis') {
            steps {
                sh 'mvn checkstyle:check'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn test'
            }
        }

        stage('Dependencies') {
            steps {
                sh 'mvn dependency:tree'
            }
        }

        stage('Package') {
            steps {
                sh 'mvn package -DskipTests'
            }
        }
        stage('Configuration Check') {
            steps {
                withCredentials([
                    string(
                        credentialsId: 'order-cancel-key',
                        variable: 'ORDER_CANCEL_KEY'
                    )
                ]) {
                    sh '''
                        set +x

                        case "$APP_ENV" in
                            dev|test) ;;
                            *) exit 1 ;;
                        esac

                        mvn dependency:copy-dependencies -DincludeScope=runtime

                        java -Dapp.config=config/$APP_ENV.properties \
                            -cp "target/ticket-system-1.0-SNAPSHOT.jar:target/dependency/*" \
                            org.example.Main --no-metrics
                    '''
                }
            }
        }
    }
}