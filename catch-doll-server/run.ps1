$env:JAVA_HOME = "C:\Program Files\Java\jdk-25.0.2"
$env:MAVEN_HOME = "C:\Users\ALLEN\.m2\apache-maven-3.9.6"
$env:PATH = "$env:JAVA_HOME\bin;$env:MAVEN_HOME\bin;$env:PATH"
Set-Location "D:\ssy_project\catch-doll\catch-doll-server"
mvn spring-boot:run