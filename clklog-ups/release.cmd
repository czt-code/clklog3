call mvnw release:prepare
call mvnw release:perform -Darguments="-Dmaven.javadoc.skip=true -Dmaven.deploy.skip=true"