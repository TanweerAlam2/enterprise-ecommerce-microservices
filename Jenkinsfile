pipeline {
    agent any

    parameters {
        booleanParam(
            name: 'CONFIRM_CLEANUP',
            defaultValue: false,
            description: 'Confirm complete project resource deletion'
        )
    }

    stages {

        stage('Validate Cleanup') {
            steps {
                script {
                    if (!params.CONFIRM_CLEANUP) {
                        error('Cleanup cancelled. Set CONFIRM_CLEANUP=true.')
                    }
                }

                sh '''
                    set -e

                    echo "Validating Docker..."
                    docker info

                    echo "Validating Kubernetes..."
                    export KUBECONFIG=/var/lib/jenkins/.kube/config

                    kubectl config current-context
                    kubectl get nodes
                '''
            }
        }

        stage('Delete Kubernetes Resources') {
            steps {
                sh '''
                    set -e

                    export KUBECONFIG=/var/lib/jenkins/.kube/config

                    echo "Deleting project deployments..."

                    for svc in auth-service product-service inventory-service order-service
                    do
                        kubectl delete deployment "$svc" \
                            --ignore-not-found=true

                        kubectl delete service "$svc" \
                            --ignore-not-found=true
                    done

                    echo "Deleting project ConfigMaps and Secrets..."

                    kubectl delete configmap \
                        --all --ignore-not-found=true

                    kubectl delete secret \
                        --all --ignore-not-found=true

                    echo "Deleting project PVCs..."

                    for pvc in $(kubectl get pvc -o name)
                    do
                        echo "Review PVC before deletion: $pvc"
                    done

                    echo "Remaining Kubernetes resources:"
                    kubectl get all
                    kubectl get pvc
                '''
            }
        }

        stage('Delete Docker Project Resources') {
            steps {
                sh '''
                    set -e

                    SERVICES="auth-service product-service inventory-service order-service"

                    for svc in $SERVICES
                    do
                        echo "Removing containers for $svc"

                        docker ps -aq \
                            --filter "ancestor=tanweerkhan/$svc" |
                            xargs -r docker rm -f

                        echo "Removing project images for $svc"

                        docker image rm -f \
                            "tanweerkhan/$svc:${BUILD_NUMBER}" \
                            "tanweerkhan/$svc:latest" \
                            2>/dev/null || true
                    done

                    echo "Docker project resource cleanup completed."
                '''
            }
        }

        stage('Remove Jenkins Workspace Files') {
            steps {
                cleanWs()
                echo 'Jenkins workspace cleaned.'
            }
        }

        stage('Final Verification') {
            steps {
                sh '''
                    export KUBECONFIG=/var/lib/jenkins/.kube/config

                    echo "========== KUBERNETES =========="
                    kubectl get deployments
                    kubectl get pods
                    kubectl get services

                    echo "========== DOCKER =========="
                    docker images

                    echo "Cleanup verification completed."
                '''
            }
        }
    }

    post {
        success {
            echo 'Project cleanup completed.'
        }

        failure {
            echo 'Cleanup failed. Review Jenkins console output.'
        }
    }
}

