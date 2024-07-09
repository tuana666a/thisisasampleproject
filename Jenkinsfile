pipeline {
    agent any
    environment {
        REGISTRY_URL = 'registry2.parkngo.vn'
        IMAGE_NAME = 'registry2.parkngo.vn/parkngo-cloud-backend'
        BUILD_TAG_MONTHLY = sh (script: 'date +"%Y.%m"', returnStdout: true).trim()
        BUILD_TAG_DAILY = sh (script: 'date +"%Y.%m.%d"', returnStdout: true).trim()
        BUILD_TAG_SECONDLY = sh (script: 'date +"%Y.%m.%d.%H%M%S"', returnStdout: true).trim()
        TELEGRAM_BOT_TOKEN = credentials('telegram-bot-token')
        TELEGRAM_CHAT_ID = credentials('telegram-chat-id')
    }
    stages {
        stage("Package") {
            agent {
                docker {
                    image 'maven:3.9.3-amazoncorretto-8'
                    args '-v $HOME/.m2:/var/maven/.m2 -e HOME=/var/maven -e MAVEN_CONFIG=/var/maven/.m2'
                    // Run the container on the node specified at the
                    // top-level of the Pipeline, in the same workspace,
                    // rather than on a new node entirely:
                    reuseNode true
                }
            }
            steps {
                script {
                    withCredentials([file(credentialsId: "settings-xml-file", variable: 'settingsXmlFile')]) {
                        // do something with the file, for instance
                        sh "mvn -U -s $settingsXmlFile -Duser.home=/var/maven clean package"
                    }
                }
            }
        }
        stage('Build') {
            steps {
                script {
                    // Build the Docker image
                    sh 'docker build --pull . \
                    -t $IMAGE_NAME:$BUILD_TAG_SECONDLY \
                    -t $IMAGE_NAME:$BUILD_TAG_DAILY \
                    -t $IMAGE_NAME:$BUILD_TAG_MONTHLY \
                    -t $IMAGE_NAME:latest'
                }
            }
        }
        stage('Push') {
            steps {
                script {
                    withCredentials([usernamePassword(credentialsId: 'registry-login', usernameVariable: 'USERNAME', passwordVariable: 'PASSWORD')]) {
                        sh 'docker login $REGISTRY_URL -u $USERNAME -p $PASSWORD'
                    }
                    // Push the Docker image to a Docker registry
                    sh 'docker push $IMAGE_NAME:latest'
                    sh 'docker push $IMAGE_NAME:$BUILD_TAG_SECONDLY'
                    sh 'docker push $IMAGE_NAME:$BUILD_TAG_DAILY'
                    sh 'docker push $IMAGE_NAME:$BUILD_TAG_MONTHLY'
                }
            }
        }
        stage('Deploy:dev') {
            when {
                branch "dev"
            }
            steps {
                script {
                    withCredentials([file(credentialsId: 'parkngo-devops-ssh-key-file', variable: 'sshKey')]) {
                        def cmd = 'ssh -q -o "StrictHostKeyChecking accept-new" -i $sshKey techpro@10.10.10.4 /usr/local/bin/rollout_backend.sh $BUILD_TAG_SECONDLY'
                        sh "${cmd}"
                    }
                    sh "./scripts/wait_for_backend.sh https://api-dev.parkngo.vn"
                }
            }
        }
        stage("Test:dev") {
            when {
                branch "dev"
            }
            agent {
                docker {
                    image 'node:20-alpine'
                    // Run the container on the node specified at the
                    // top-level of the Pipeline, in the same workspace,
                    // rather than on a new node entirely:
                    reuseNode true
                }
            }
            environment {
                workspace = "dev"
            }
            steps {
                dir("tests") {
                    script {
                        sh "npm install --omit=dev"
                        withCredentials([file(credentialsId: 'dev_secret_js', variable: 'secret_js')]) {
                            sh "cp $secret_js ./secret.dev.js"
                            sh "npx jest --no-colors endUser/ fixData/ headquarter/ headquarterUser/ parkingStation/ roleAssociation/ softwareAccount/ system/ utils"
                        }
                    }
                }
            }
        }
        stage('Deploy:prod') {
            when {
                branch "main"
            }
            steps {
                script {
                    withCredentials([file(credentialsId: 'parkngo-devops-ssh-key-file', variable: 'sshKey')]) {
                        def cmd = 'ssh -q -o "StrictHostKeyChecking accept-new" -i $sshKey techpro@10.10.10.3 /usr/local/bin/rollout_backend.sh $BUILD_TAG_SECONDLY'
                        sh "${cmd}"
                    }
                }
            }
        }
    }
    post {
        always {
            script {
                def body = "{\"chat_id\":\"$TELEGRAM_CHAT_ID\",\"disable_notification\":true,\"text\":\"${currentBuild.result} ${env.BUILD_URL}\\nimage: $IMAGE_NAME\\ntag: $BUILD_TAG_SECONDLY\"}"
                sh "curl -X POST https://api.telegram.org/bot$TELEGRAM_BOT_TOKEN/sendMessage -H 'Content-Type: application/json' -d '${body}'"
            }
        }
    }
}