#!/usr/bin/env groovy

def call(Map stageParams) {

    def requirementsDir = stageParams.requirementsDir
    def pyProject       = stageParams.pyProject
    def testCommand     = stageParams.testCommand
    def withMigration   = stageParams.withMigration
    def credentialEnv   = stageParams.credentialEnv
    def fileManage      = stageParams.fileManage ?: 'manage.py'

    sh 'pip install --root-user-action=ignore --upgrade pip'

    if (requirementsDir?.trim()) {
        sh "pip install --root-user-action=ignore --no-cache-dir -r ${requirementsDir}"
    }

    if (pyProject?.trim()) {
        sh "pip install -e \".[${pyProject}]\""
    }

    sh 'python -c "import coverage" 2>/dev/null || pip install --root-user-action=ignore coverage'

    def runTests = {
        if (withMigration == "true") {
            sh "export DJANGO_READ_DOT_ENV_FILE=True && python ${fileManage} migrate"
        }

        sh "${testCommand}"
        sh 'coverage xml'
    }

    if (credentialEnv?.trim()) {
        withCredentials([file(credentialsId: credentialEnv, variable: 'env')]) {
            sh 'touch .env'
            sh 'cp "$env" ".env"'
            sh 'export DJANGO_READ_DOT_ENV_FILE=True'

            runTests()
        }
    } else {
        echo "credentialEnv vazio — executando sem withCredentials"
        runTests()
    }

    env.PYTHON_VERSION = sh(
        script: "python --version | awk '{print \$2}'",
        returnStdout: true
    ).trim()

    stash name: 'coverage', includes: 'coverage.xml'

    recordCoverage(
        tools: [[parser: 'COBERTURA', pattern: 'coverage.xml']],
        sourceCodeRetention: 'MODIFIED'
    )
}