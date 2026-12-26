
stage('Kubernetes Connection Check') {
    steps {
        sh '''
            set -e

            export KUBECONFIG=/var/lib/jenkins/.kube/config

            echo "===================================="
            echo "KUBERNETES CONNECTION CHECK"
            echo "===================================="

            echo "Step 1: Checking kubeconfig..."
            test -f "$KUBECONFIG"

            echo "Step 2: Checking current context..."
            kubectl config current-context

            echo "Step 3: Checking API server..."
            kubectl cluster-info

            echo "Step 4: Checking Kubernetes nodes..."
            kubectl get nodes

            echo "Step 5: Checking cluster connectivity..."
            kubectl get namespaces

            echo "Step 6: Checking Kubernetes pods..."
            kubectl get pods -A

            echo "===================================="
            echo "KUBERNETES CONNECTION VERIFIED"
            echo "===================================="
        '''
    }
}
