ifeq ($(OS),Windows_NT)
MVNW := mvnw.cmd
else
MVNW := ./mvnw
endif

.PHONY: format check test package clean

format:
	$(MVNW) -B spotless:apply

check:
	$(MVNW) -B verify

test:
	$(MVNW) -B test

package:
	$(MVNW) -B package

clean:
	$(MVNW) -B clean
