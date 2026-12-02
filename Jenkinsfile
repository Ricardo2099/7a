
pipeline {
    agent any

    tools {
        maven 'Maven3'
    }

    stages {
        stage('Build') {
            steps {
                echo 'Compilando el proyecto 7A...'
                bat 'mvn -B clean package -DskipTests'
            }
        }

        stage('Test') {
            steps {
                echo 'Ejecutando pruebas JUnit...'
                bat 'mvn -B verify'
            }
            post {
                always {
                    junit allowEmptyResults: true,
                          testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Deliver') {
            steps {
                echo 'Ejecutando los casos configurados en Main...'
                bat 'java -cp target/classes Main'
                echo 'Generando artefactos...'
                archiveArtifacts artifacts: 'target/*.jar,resultado.txt',
                                 fingerprint: true
            }
        }
    }

    post {
        success {
            echo 'BUILD SUCCESS: Pipeline completado.'
        }
        failure {
            echo 'BUILD FAILURE: Se encontraron errores.'
        }
    }
}

