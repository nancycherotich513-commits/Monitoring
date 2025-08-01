#!/usr/bin/env groovy
pipeline {
    agent any

    environment{
        appTag = "quick-sight-backend:${env.BUILD_NUMBER}"
    }

     tools {
        maven 'M3'
     }

      stages {

        stage('Package') {
            steps {
                sh 'mvn clean package -DskipTests -e' //
            }
        }

        stage('Build Docker') {
          steps {
              script {
                  docker.withTool('docker') {
                      app=docker.build(appTag)
                  }
              }
          }
        }
        stage('Deploy Docker'){
            steps {
              sh "docker stop quick-sight-backend || true && docker rm -f quick-sight-backend || true"
              sh 'docker run --name quick-sight-backend -d -p 8095:8095 --restart always --log-opt max-size=50m --log-opt max-file=2 ${appTag}'
            }
        }
      }

    post {
        success {
            echo 'Build and Deploy succeeded!'
        }
        failure {
            echo 'Build or Deploy failed!'
        }
    }
}