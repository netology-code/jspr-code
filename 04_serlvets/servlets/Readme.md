Для себя

Использовал такую штуку https://github.com/heroku/webapp-runner

Вот ещё инструкция https://devcenter.heroku.com/articles/java-webapp-runner

Необходимо сначала очистить репозиторий через clean и далее снова запустить package 

```bash
java -jar target/dependency/webapp-runner.jar target/servlets-1.0-SNAPSHOT.war 
```
