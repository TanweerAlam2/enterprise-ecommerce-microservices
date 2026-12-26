pipeline {
    agent any

    tools {
        jdk 'JDK21'
        maven 'Maven3'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Java Verification') {
            steps {
                sh '''
                    echo "Checking Java version"
                    java -version

                    echo "Checking Java compiler"
                    javac -version

                    echo "Checking Maven"
                    mvn -version
                '''
            }
        }

        stage('Build and Test') {
            steps {
                sh '''
                    set -e

                    for svc in auth-service product-service inventory-service order-service
                    do
                        echo "Building $svc"
                        mvn -f "$svc/pom.xml" clean verify
                    done
                '''
            }
        }

        stage('Docker Build') {
            steps {
                script {
                    def services = [
                        'auth-service',
                        'product-service',
                        'inventory-service',
                        'order-service'
                    ]

                    for (svc in services) {
                        sh """
                            docker build \
                              -t tanweerkhan/${svc}:${BUILD_NUMBER} \
                              -t tanweerkhan/${svc}:latest \
                              -f ${svc}/Dockerfile ${svc}
                        """
                    }
                }
            }
        }

        stage('Docker Hub Push') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_PASS'
                    )
                ]) {
                    sh '''
                        set -e

                        echo "$DOCKER_PASS" | docker login \
                          -u "$DOCKER_USER" --password-stdin

                        for svc in auth-service product-service inventory-service order-service
                        do
                            echo "Pushing $svc"

                            docker push tanweerkhan/$svc:$BUILD_NUMBER
                            docker push tanweerkhan/$svc:latest
                        done

                        docker logout
                    '''
                }
            }
        }

        stage('Trivy Security Scan') {
            steps {
                script {
                    def services = [
                        'auth-service',
                        'product-service',
                        'inventory-service',
                        'order-service'
                    ]

                    sh '''
                        set -e

                        mkdir -p /var/lib/jenkins/trivy-tmp
                        mkdir -p /var/lib/jenkins/trivy-cache

                        export TMPDIR=/var/lib/jenkins/trivy-tmp

                        echo "Checking available storage"
                        df -h /var/lib/jenkins
                    '''

                    for (svc in services) {
                        sh """
                            set -e

                            export TMPDIR=/var/lib/jenkins/trivy-tmp

                            echo "================================"
                            echo "Scanning ${svc}"
                            echo "================================"

                            trivy image \
                              --cache-dir /var/lib/jenkins/trivy-cache \
                              --timeout 15m \
                              --parallel 2 \
                              --severity HIGH,CRITICAL \
                              --exit-code 0 \
                              tanweerkhan/${svc}:${BUILD_NUMBER}
                        """
                    }
                }
            }
        }
    }
}
