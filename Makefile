ifeq ($(OS),Windows_NT)
MVNW := mvnw.cmd
else
MVNW := ./mvnw
endif

ifeq ($(OS),Windows_NT)
DIST_CHECK := powershell -NoProfile -ExecutionPolicy Bypass -File scripts/verify-distribution.ps1
else
DIST_CHECK := bash scripts/verify-distribution.sh
endif

FULL_SMOKE_DIR ?= target/full-smoke

.PHONY: format check test package clean preview ui-smoke full-smoke distribution-check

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

preview:
	$(MVNW) -B javafx:run -Djavafx.mainClass=org.fxstudy.oraclefx.engine.pipe.AssetPipelineCli

ui-smoke:
	$(MVNW) -B javafx:run -Djavafx.mainClass=org.fxstudy.oraclefx.utils.UiSmoke

full-smoke:
	$(MVNW) -B javafx:run -Djavafx.mainClass=org.fxstudy.oraclefx.utils.fullsmoke.FullSmokeRunner -Djavafx.args=$(FULL_SMOKE_DIR)

distribution-check:
	$(DIST_CHECK)
