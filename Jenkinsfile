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
        DEPLOY_DIR = '/Users/makarchikov/JenkinsDeploy/TicketSystem'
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
        stage('Deploy') {
            steps {
                sh '''
                    set -e

                    test -f target/ticket-system-1.0-SNAPSHOT.jar
                    test -f config/dev.properties
                    test -f config/test.properties

                    mkdir -p "$DEPLOY_DIR/config"
                    mkdir -p "$DEPLOY_DIR/backup"

                    if [ -f "$DEPLOY_DIR/application.jar" ]; then
                        cp "$DEPLOY_DIR/application.jar" \
                            "$DEPLOY_DIR/backup/previous-application.jar"
                    fi

                    cp target/ticket-system-1.0-SNAPSHOT.jar \
                        "$DEPLOY_DIR/application.jar"

                    cp config/dev.properties "$DEPLOY_DIR/config/"
                    cp config/test.properties "$DEPLOY_DIR/config/"

                    test -f "$DEPLOY_DIR/application.jar"
                    test -f "$DEPLOY_DIR/config/dev.properties"
                    test -f "$DEPLOY_DIR/config/test.properties"

                    echo "Deployment completed successfully"
                '''
            }
        }

        stage('Run and Verify') {
            steps {
                withCredentials([
                    string(
                        credentialsId: 'order-cancel-key',
                        variable: 'ORDER_CANCEL_KEY'
                    )
                ]) {
                    sh '''
                        set -e
                        set +x

                        case "$APP_ENV" in
                            dev|test) ;;
                            *) exit 1 ;;
                        esac

                        cd "$DEPLOY_DIR"

                        if java -Dapp.config=config/$APP_ENV.properties \
                            -jar application.jar --no-metrics > run.log 2>&1
                        then
                            cat run.log
                        else
                            cat run.log
                            exit 1
                        fi

                        grep -Fq "Environment: $APP_ENV" run.log
                        grep -Fq "Order cancelled successfully" run.log

                        if [ "$APP_ENV" = "dev" ]; then
                            grep -Fq "Available tickets: 5" run.log
                            grep -Fq "Max tickets per order: 2" run.log
                            grep -Fq "Order rejected: Order limit exceeded" run.log
                        else
                            grep -Fq "Available tickets: 10" run.log
                            grep -Fq "Max tickets per order: 4" run.log
                            grep -Fq "Order completed successfully" run.log
                        fi

                        echo "Smoke testing passed"
                    '''
                }
            }
            post {
                failure {
                    sh '''
                        set -e

                        if [ -f "$DEPLOY_DIR/backup/previous-application.jar" ]; then
                            cp "$DEPLOY_DIR/backup/previous-application.jar" \
                                "$DEPLOY_DIR/application.jar"

                            echo "Rollback completed successfully"
                        else
                            echo "Rollback impossible: no previous version"
                        fi
                    '''
                }
            }
        }
    }
}