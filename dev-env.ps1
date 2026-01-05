# dev-env.ps1
# Configura o ambiente de desenvolvimento com JDK 21 e Maven 3.9.6 portáteis.
# Execute este script sempre que abrir o terminal para garantir a versão correta.

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$JdkPath = Join-Path $ScriptDir "tools\jdk21\jdk-21.0.3+9"
$MavenPath = Join-Path $ScriptDir "tools\apache-maven-3.9.6\bin"

Write-Host "Configurando Variaveis de Ambiente..." -ForegroundColor Cyan

# Definir JAVA_HOME
$env:JAVA_HOME = $JdkPath
Write-Host "JAVA_HOME configurado para: $env:JAVA_HOME" -ForegroundColor Green

# Adicionar ao PATH (Maven e Java)
$env:Path = "$MavenPath;$JdkPath\bin;$env:Path"

Write-Host "Verificando Versoes:" -ForegroundColor Cyan
mvn -v
java -version

Write-Host "`nAmbiente Pronto! Pode rodar seus builds agora." -ForegroundColor Green
Write-Host "Dica: Se estiver no VSCode, defina 'java.home' em .vscode/settings.json para este caminho tambem." -ForegroundColor Yellow
