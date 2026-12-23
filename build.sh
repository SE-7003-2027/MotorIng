
#!/bin/bash

BUILD_DIR="out"

build() {
	echo "Compiling MotorIng..."

	mkdir -p "$BUILD_DIR"

	javac -d "$BUILD_DIR" $(find src demo -name "*.java")

	if [ $? -eq 0 ]; then
		echo "Compilation successful."
	else
		echo "Compilation failed."
		exit 1
	fi
}

demo() {
	build

	echo ""
	echo "Running Demo 1..."
	echo ""

	java -cp "$BUILD_DIR" demo.Demo
}

demop() {
	build

	echo ""
	echo "Running Demo Platformer..."
	echo ""

	java -cp "$BUILD_DIR" demo.DemoPlatformerTrue
}

JUNIT_JAR="lib/junit-platform-console-standalone-1.11.4.jar"
TEST_DIR="out-test"

tests() {
	if [ ! -f "$JUNIT_JAR" ]; then
		echo "JUnit not found: $JUNIT_JAR"
		echo "Download it with:"
		echo "  mkdir -p lib && curl -L -o $JUNIT_JAR https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar"
		exit 1
	fi

	echo "Compiling tests..."

	mkdir -p "$TEST_DIR"

	javac -d "$TEST_DIR" -cp "$JUNIT_JAR" $(find src test -name "*.java")

	if [ $? -ne 0 ]; then
		echo "Test compilation failed."
		exit 1
	fi

	java -jar "$JUNIT_JAR" execute -cp "$TEST_DIR" --scan-classpath
}

clean() {
	echo "Cleaning generated files..."
	rm -rf "$BUILD_DIR" "$TEST_DIR"
	echo "Done."
}

case "$1" in
	build)
		build
		;;
	demo)
		demo
		;;
	demop)
		demop
		;;
	test)
		tests
		;;
	clean)
		clean
		;;
	*)
		echo "Usage:"
		echo "  ./build.sh build"
		echo "  ./build.sh demo"
		echo "  ./build.sh demop"
		echo "  ./build.sh test"
		echo "  ./build.sh clean"
		exit 1
		;;
esac
