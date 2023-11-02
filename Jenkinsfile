pipeline {
    agent any
    triggers {
        gitlab(triggerOnPush: true, triggerOnMergeRequest: true, branchFilterType: 'All')
    }
    environment {
        IMAGE_NAME = 'registry2.parkngo.vn/parkngo-cloud-backend'
        BUILD_TAG_MONTHLY = sh (script: 'date +"%Y.%m"', returnStdout: true).trim()
        BUILD_TAG_DAILY = sh (script: 'date +"%Y.%m.%d"', returnStdout: true).trim()
        BUILD_TAG_SECONDLY = sh (script: 'date +"%Y.%m.%d.%H%M%S"', returnStdout: true).trim()
        TELEGRAM_BOT_TOKEN = credentials('telegram-bot-token')
        TELEGRAM_CHAT_ID = credentials('telegram-ci-cd-chat-id')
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
            when {
                branch 'main'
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
                branch 'main'
            }
            steps {
                script {
                    // Push the Docker image to a Docker registry
                    sh 'docker push $IMAGE_NAME:latest'
                    sh 'docker push $IMAGE_NAME:$BUILD_TAG_SECONDLY'
                    sh 'docker push $IMAGE_NAME:$BUILD_TAG_DAILY'
                    sh 'docker push $IMAGE_NAME:$BUILD_TAG_MONTHLY'
                }
            }
        }
    }
    post {
        always {
            script {
                def msg = "${currentBuild.result} ${env.BUILD_URL}"
                sh "echo \"${msg}\""
                sh 'curl -X POST https://api.telegram.org/bot$TELEGRAM_BOT_TOKEN/sendMessage -d "chat_id=$TELEGRAM_CHAT_ID" -d "text=' + msg + '"'
            }
        }
    }
}