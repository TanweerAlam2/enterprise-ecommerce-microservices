
pipeline {
    agent any

    options {
        skipDefaultCheckout(true)
        timestamps()
        disableConcurrentBuilds()
    }

    parameters {
        booleanParam(
            name: 'CONFIRM_CLEANUP',
            defaultValue: false,
            description: 'Confirm deletion of Enterprise Ecommerce project resources'
        )

        string(
            name: 'K8S_NAMESPACE',
            defaultValue: 'default',
            description: 'Kubernetes namespace used for verification'
        )

        booleanParam(
            name: 'REMOVE_PROJECT_LABELED_DOCKER_DATA',
            defaultValue: false,
            description: 'Also remove Docker volumes and networks labeled for this project'
        )
    }

    environment {
        KUBECONFIG = '/var/lib/jenkins/.kube/config'
        DOCKER_USER = 'tanweerkhan'
        PROJECT_NAME = 'enterprise-ecommerce-microservices'
    }

    stages {

        // =========================================
        // 1. CHECKOUT
        // =========================================

        stage('Checkout') {
            steps {
                checkout scm

                echo 'Project source code checked out.'
            }
        }

        // =========================================
        // 2. VALIDATE CLEANUP
        // =========================================

        stage('Validate Cleanup') {
            steps {
                script {
                    if (!params.CONFIRM_CLEANUP) {
                        error(
                            'Cleanup cancelled. Enable CONFIRM_CLEANUP=true.'
                        )
                    }

                    echo 'Cleanup confirmation successful.'
                    echo "Project: ${env.PROJECT_NAME}"
                }
            }
        }

        // =========================================
        // 3. KUBERNETES CONNECTION
        // =========================================

        stage('Kubernetes Connection Check') {
            steps {
                sh '''
                    set -e

                    echo "Checking Kubernetes configuration..."

                    test -f "$KUBECONFIG"

                    kubectl config current-context

                    echo "Checking Kubernetes nodes..."

                    kubectl get nodes

                    echo "Kubernetes connection successful."
                '''
            }
        }

        // =========================================
        // 4. DELETE KUBERNETES RESOURCES
        // =========================================

        stage('Delete Kubernetes Resources') {
            steps {
                sh '''
                    set -e

                    echo "===================================="
                    echo "Deleting Kubernetes Project Resources"
                    echo "===================================="

                    if [ -d k8s ]; then

                        echo "Deleting resources defined in k8s/"

                        kubectl delete -f k8s/ \
                            --ignore-not-found=true \
                            --wait=true \
                            --timeout=120s

                    else
                        echo "WARNING: k8s directory not found."
                    fi

                    echo "Kubernetes cleanup completed."
                '''
            }
        }

        // =========================================
        // 5. DELETE DOCKER CONTAINERS
        // =========================================

        stage('Delete Docker Containers') {
            steps {
                sh '''
                    set -e

                    echo "Checking Docker connection..."

                    docker info >/dev/null

                    for svc in auth-service product-service inventory-service order-service
                    do

                        echo "================================"
                        echo "Cleaning containers for $svc"
                        echo "================================"

                        for tag in "$BUILD_NUMBER" "latest"
                        do

                            IMAGE="$DOCKER_USER/$svc:$tag"

                            CONTAINERS=$(docker ps -aq \
                                --filter "ancestor=$IMAGE")

                            if [ -n "$CONTAINERS" ]; then

                                docker stop $CONTAINERS || true

                                docker rm -f $CONTAINERS || true

                            else
                                echo "No containers found for $IMAGE"
                            fi

                        done

                    done

                    echo "Docker container cleanup completed."
                '''
            }
        }

        // =========================================
        // 6. DELETE DOCKER IMAGES
        // =========================================

        stage('Delete Docker Images') {
            steps {
                sh '''
                    set -e

                    echo "Removing project Docker images..."

                    for svc in auth-service product-service inventory-service order-service
                    do

                        echo "Removing $svc images"

                        docker image rm \
                            "$DOCKER_USER/$svc:$BUILD_NUMBER" || true

                        docker image rm \
                            "$DOCKER_USER/$svc:latest" || true

                    done

                    echo "Docker image cleanup completed."
                '''
            }
        }

        // =========================================
        // 7. OPTIONAL DOCKER VOLUMES & NETWORKS
        // =========================================

        stage('Delete Project Docker Data') {
            when {
                expression {
                    return params.REMOVE_PROJECT_LABELED_DOCKER_DATA
                }
            }

            steps {
                sh '''
                    set -e

                    LABEL="com.docker.compose.project=$PROJECT_NAME"

                    echo "Removing project-labeled Docker volumes..."

                    VOLUMES=$(docker volume ls -q \
                        --filter "label=$LABEL")

                    if [ -n "$VOLUMES" ]; then
                        docker volume rm $VOLUMES
                    else
                        echo "No project-labeled volumes found."
                    fi

                    echo "Removing project-labeled Docker networks..."

                    NETWORKS=$(docker network ls -q \
                        --filter "label=$LABEL")

                    if [ -n "$NETWORKS" ]; then
                        docker network rm $NETWORKS || true
                    else
                        echo "No project-labeled networks found."
                    fi

                    echo "Project Docker data cleanup completed."
                '''
            }
        }

        // =========================================
        // 8. REMOVE JENKINS WORKSPACE
        // =========================================

        stage('Remove Jenkins Workspace Files') {
            steps {
                echo 'Removing current Jenkins project workspace...'

                deleteDir()

                echo 'Jenkins workspace cleanup completed.'
            }
        }

        // =========================================
        // 9. FINAL VERIFICATION
        // =========================================

        stage('Final Verification') {
            steps {
                sh '''
                    echo "===================================="
                    echo "FINAL CLEANUP VERIFICATION"
                    echo "===================================="

                    echo "Kubernetes deployments and services:"

                    kubectl get deployments,services -A || true

                    echo "Docker containers:"

                    docker ps -a || true

                    echo "Remaining project Docker images:"

                    docker images "$DOCKER_USER/auth-service" \
                        "$DOCKER_USER/product-service" \
                        "$DOCKER_USER/inventory-service" \
                        "$DOCKER_USER/order-service" || true

                    echo "===================================="
                    echo "CLEANUP VERIFICATION COMPLETED"
                    echo "===================================="
                '''
            }
        }
    }

    // =========================================
    // POST ACTIONS
    // =========================================

    post {

        success {
            echo '''
            ====================================
            PROJECT CLEANUP SUCCESSFUL
            ====================================
            Kubernetes resources processed.
            Docker containers processed.
            Docker images processed.
            Jenkins workspace removed.
            ====================================
            '''
        }

        failure {
            echo '''
            CLEANUP FAILED!
            Check Jenkins console output.
            Some resources may still exist.
            '''
        }

        always {
            echo 'Cleanup pipeline execution finished.'
        }
    }
}
