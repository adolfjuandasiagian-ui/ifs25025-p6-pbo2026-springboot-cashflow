pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build, Test, dan Cek Coverage') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'chmod +x mvnw'
                        sh './mvnw -B clean verify'
                    } else {
                        bat '.\\mvnw.cmd -B clean verify'
                    }
                }
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true
            archiveArtifacts artifacts: 'target/site/jacoco/**', allowEmptyArchive: true
        }
        success {
            echo 'Build, tes, dan Jacoco check berhasil.'
        }
        failure {
            echo 'Build gagal. Periksa log tes atau aturan coverage Jacoco.'
        }
    }
}