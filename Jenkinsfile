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
            when {
                anyOf {
                    changeset "src/**/*"
                    changeset "pom.xml"
                    changeset "Dockerfile"
                }
            }
            agent {
                docker {
                    image 'maven:3.9-amazoncorretto-17-alpine'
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
            when { 
                anyOf {
                    changeset "src/**/*"
                    changeset "pom.xml"
                    changeset "Dockerfile"
                }
            }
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
            when { 
                anyOf {
                    changeset "src/**/*"
                    changeset "pom.xml"
                    changeset "Dockerfile"
                }
            }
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
        stage('Deploy') {
            parallel {
                stage('Deploy(dev)') {
                    when { 
                        branch "dev"
                        anyOf {
                            changeset "src/**/*"
                            changeset "pom.xml"
                            changeset "Dockerfile"
                        }
                    }
                    steps {
                        script {
                            withCredentials([file(credentialsId: 'parkngo-devops-ssh-key-file', variable: 'sshKey')]) {
                                def cmd = 'ssh -q -o "StrictHostKeyChecking accept-new" -i $sshKey techpro@10.10.10.4 /usr/local/bin/rollout_backend.sh $BUILD_TAG_SECONDLY'
                                sh "${cmd}"
                            }
                            sh "./scripts/wait_for_backend.sh https://api-dev.parkngo.vn"
                            def msg = "{\"chat_id\":\"$TELEGRAM_CHAT_ID\",\"disable_notification\":true,\"text\":\"OK: Deploy(dev)\\njob: ${env.BUILD_URL}\\nimage: $IMAGE_NAME:$BUILD_TAG_SECONDLY\"}"
                            // https://stackoverflow.com/questions/42873285/curl-retry-mechanism
                            sh "curl --connect-timeout 30 --max-time 30 --retry 10 --retry-delay 6 -X POST https://api.telegram.org/bot$TELEGRAM_BOT_TOKEN/sendMessage -H 'Content-Type: application/json' -d '${msg}'"
                        }
                    }
                }
                stage('Deploy(prod)') {
                    when {
                        branch "main"
                        anyOf {
                            changeset "src/**/*"
                            changeset "pom.xml"
                            changeset "Dockerfile"
                        }
                    }
                    steps {
                        script {
                            withCredentials([file(credentialsId: 'parkngo-devops-ssh-key-file', variable: 'sshKey')]) {
                                def cmd = 'ssh -q -o "StrictHostKeyChecking accept-new" -i $sshKey techpro@10.10.10.3 /usr/local/bin/rollout_backend.sh $BUILD_TAG_SECONDLY'
                                sh "${cmd}"
                            }
                            sh "./scripts/wait_for_backend.sh https://api.parkngo.vn"
                            def msg = "{\"chat_id\":\"$TELEGRAM_CHAT_ID\",\"disable_notification\":true,\"text\":\"OK: Deploy(main)\\njob: ${env.BUILD_URL}\\nimage: $IMAGE_NAME:$BUILD_TAG_SECONDLY\"}"
                            // https://stackoverflow.com/questions/42873285/curl-retry-mechanism
                            sh "curl --connect-timeout 30 --max-time 30 --retry 10 --retry-delay 6 -X POST https://api.telegram.org/bot$TELEGRAM_BOT_TOKEN/sendMessage -H 'Content-Type: application/json' -d '${msg}'"
                        }
                    }
                }
            }
        }
        stage("Test") {
            parallel {
                stage("Test(dev)") {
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
                    steps {
                        dir("tests") {
                            script {
                                sh "npm install --omit=dev"
                                withCredentials([file(credentialsId: 'secret_dev_js', variable: 'secret_js')]) {
                                    sh "cp $secret_js ./secret.dev.js"
                                    sh "PROFILE=dev npx jest ."
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    post {
        always {
            script {
                def msg = "{\"chat_id\":\"$TELEGRAM_CHAT_ID\",\"disable_notification\":true,\"text\":\"${currentBuild.result}: ${env.BUILD_URL}\"}"
                // https://stackoverflow.com/questions/42873285/curl-retry-mechanism
                sh "curl --connect-timeout 30 --max-time 30 --retry 10 --retry-delay 6 -X POST https://api.telegram.org/bot$TELEGRAM_BOT_TOKEN/sendMessage -H 'Content-Type: application/json' -d '${msg}'"
            }
        }
    }
}