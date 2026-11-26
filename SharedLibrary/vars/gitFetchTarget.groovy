#!/usr/bin/env groovy

// Faz o fetch autenticado da branch alvo do PR (env.CHANGE_TARGET).
// Usa o binding gitUsernamePassword (Git plugin), que configura o GIT_ASKPASS
// para o git usar a credencial sem expor o token na URL nem no log.
def call(Map stageParams = [:]) {

    def credentialsId = stageParams.credentialsId ?: 'github-access-test'
    def target = stageParams.target ?: env.CHANGE_TARGET

    withCredentials([gitUsernamePassword(credentialsId: credentialsId, gitToolName: 'Default')]) {
        sh "git fetch origin refs/heads/${target}:refs/remotes/origin/${target}"
    }
    sh "git show-ref | grep ${target}"
}
