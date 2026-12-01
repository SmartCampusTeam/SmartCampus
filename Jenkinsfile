pipeline {
    agent any

    tools {
        maven 'Maven'
        jdk 'JDK 21'
    }

    stages {
        stage('Checkout') {
            steps {
                git branch: 'feature/etudiant-v',
                    credentialsId: 'github-credentials',
                    url: 'https://github.com/SmartCampusTeam/SmartCampus.git'
            }
        }

        stage('Build') {
            steps {
                bat 'mvn clean package -DskipTests'
            }
        }

        stage('Docker Build') {
            steps {
                bat '"C:\\Users\\THINKPAD\\AppData\\Local\\Programs\\DockerDesktop\\resources\\bin\\docker.exe" build -t ikramessaleh/smart-campus:latest .'
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub', usernameVariable: 'DOCKER_USER', passwordVariable: 'DOCKER_PASS')]) {
                    bat 'echo %DOCKER_PASS% | docker login -u %DOCKER_USER% --password-stdin'
                    bat '"C:\\Program Files\\Docker\\Docker\\resources\\bin\\docker.exe" push ikramessaleh/smart-campus:latest'
                }
            }
        }

        stage('Deploy Kubernetes') {
            steps {
                bat 'kubectl apply -f k8s/deployment.yaml'
                bat 'kubectl apply -f k8s/service.yaml'
                bat 'kubectl rollout status deployment/smart-campus'
            }
        }
    }

    post {
        success { echo 'Pipeline réussi' }
        failure { echo 'Pipeline échoué' }
    }
}