.PHONY: dev start test build clean

dev:            ## run the demo profile and open the browser
	scripts/dev.sh

start:
	./gradlew bootRun

test:
	./gradlew test

build:
	./gradlew build

clean:
	./gradlew clean
