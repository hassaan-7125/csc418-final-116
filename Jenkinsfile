pipeline {
    agent any

    triggers {
        pollSCM('H/2 * * * *')
    }

    options {
        disableConcurrentBuilds()
        timestamps()
    }

    environment {
        APP      = 'shopcalc-116'
        APP_PORT = '8116'
        REG_NO   = 'FA23-BSE-116'
    }

    stages {
        stage('Build') {
            steps {
                sh 'mvn -B clean compile'
            }
        }
        stage('Test') {
            steps {
                sh 'mvn -B test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }
        stage('Package') {
            steps {
                sh 'mvn -B package -DskipTests'
                archiveArtifacts artifacts: 'target/shopcalc.jar', fingerprint: true
            }
        }
        stage('Docker image') {
            steps {
                sh 'docker build -t $APP:$BUILD_NUMBER .'
            }
        }
        stage('Approval') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    input message: "Deploy build ${env.BUILD_NUMBER}?", ok: 'Deploy'
                }
            }
        }
        stage('Deploy') {
            steps {
                sh '''
                    docker rm -f $APP || true
                    docker run -d --name $APP --restart unless-stopped \
                        -e REG_NO=$REG_NO -p $APP_PORT:8080 $APP:$BUILD_NUMBER
                '''
            }
        }
        stage('Smoke test') {
            steps {
                sh '''
                    curl -fsS --retry 15 --retry-delay 2 --retry-all-errors \
                        http://localhost:$APP_PORT/health

                    check() {
                        actual=$(curl -fsS "http://localhost:$APP_PORT/score?x=$1")
                        echo "score($1): expected $2, got $actual"
                        [ "$actual" = "$2" ]
                    }
                    check 5 62
                    check 7 82
                '''
            }
        }
    }

    post {
        success {
            echo "SUCCESS: build ${env.BUILD_NUMBER} of ${env.APP} is live on port ${env.APP_PORT}."
        }
        failure {
            echo "FAILURE: build ${env.BUILD_NUMBER} failed. Check the first red stage in this log."
        }
        always {
            // Remove old builds but keep the image the container is running, then prune.
            sh '''
                running=$(docker inspect -f '{{.Config.Image}}' $APP 2>/dev/null || true)
                docker images $APP --format '{{.Repository}}:{{.Tag}}' | grep -vxF "$running" | xargs -r docker rmi
                docker image prune -f
            '''
        }
    }
}
