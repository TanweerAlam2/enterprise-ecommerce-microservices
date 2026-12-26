pipeline {
    agent any
    tools { jdk 'JDK21'; maven 'Maven3' }
    environment {
        IMAGE_PREFIX = 'your-dockerhub-user'
        VERSION = "1.${BUILD_NUMBER}"
    }
    stages {
        stage('Checkout') { steps { checkout scm } }
        stage('Build and Test') {
            steps {
                sh '''
                  set -e
                  for svc in auth-service product-service inventory-service order-service; do
                    mvn -f "$svc/pom.xml" clean verify
                  done
                '''
            }
        }
        stage('Docker Build') {
            steps {
                sh '''
                  set -e
                  for svc in auth-service product-service inventory-service order-service; do
                    docker build -t "$IMAGE_PREFIX/$svc:$VERSION" "./$svc"
                  done
                '''
            }
        }
        stage('Image Scan') {
            steps {
                sh '''
                  set -e
                  for svc in auth-service product-service inventory-service order-service; do
                    trivy image --exit-code 1 --severity HIGH,CRITICAL "$IMAGE_PREFIX/$svc:$VERSION"
                  done
                '''
            }
        }
    }
    post { always { junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml' } }
}
