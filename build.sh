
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

clean() {
	echo "Cleaning generated files..."
	rm -rf "$BUILD_DIR"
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
	clean)
		clean
		;;
	*)
		echo "Usage:"
		echo "  ./build.sh build"
		echo "  ./build.sh demo"
		echo "  ./build.sh demop"
		echo "  ./build.sh clean"
		exit 1
		;;
esac
