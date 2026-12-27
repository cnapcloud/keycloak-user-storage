pipeline {
    agent { label 'build' }

	environment {
       // username/password credential: HARBOR_USR, HARBOR_PSW 로 나뉘어 주입된다
       HARBOR=credentials('harbor-robot')
    }

	options {
		disableConcurrentBuilds()
		timeout(time: 30, unit: 'MINUTES') 
		buildDiscarder(logRotator(numToKeepStr: '14'))
	}

	stages {
		stage("build") {
			steps {
			   sh '''
                  make build
                '''        			       			
		    }
	    }
	    
	   // gitops 태그 갱신은 Kargo 가 Harbor 의 새 이미지를 감지해 수행한다
	   stage('push image') {	
	        steps {
                sh '''
                     echo "$HARBOR_PSW" | docker login harbor.cnapcloud.com -u "$HARBOR_USR" --password-stdin
                     make docker-build
			    ''' 	 
	  	    }
	    }

	}	

}	
