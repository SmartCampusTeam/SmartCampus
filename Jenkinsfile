pipeline {
    agent any

    tools {
        maven 'Maven'
        jdk 'JDK 21'
    }

    environment {
        DOCKER  = 'C:\\Users\\THINKPAD\\AppData\\Local\\Programs\\DockerDesktop\\resources\\bin\\docker.exe'
        KUBECTL = 'C:\\Users\\THINKPAD\\AppData\\Local\\Programs\\DockerDesktop\\resources\\bin\\kubectl.exe'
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
                bat '%DOCKER% build -t ikramessaleh/smart-campus:latest .'
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_PASS'
                )]) {
                    bat 'echo %DOCKER_PASS% | %DOCKER% login -u %DOCKER_USER% --password-stdin'
                    bat '%DOCKER% push ikramessaleh/smart-campus:latest'
                }
            }
        }

        stage('Deploy Kubernetes') {
            steps {
                bat '%KUBECTL% apply -f k8s/deployment.yaml'
                bat '%KUBECTL% apply -f k8s/service.yaml'
            }
        }
    }

    post {
        success { echo 'Pipeline réussi' }
        failure { echo 'Pipeline échoué' }
    }
}