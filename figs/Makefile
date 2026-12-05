.DEFAULT_GOAL := svg
.DELETE_ON_ERROR:

NODE ?= node
ASCIIWAVE ?= asciiwave

.PHONY: svg ascii
svg: shift-add-start-done.svg

shift-add-start-done.svg: shift-add-start-done.json render-wave.js package-lock.json Makefile
	$(NODE) render-wave.js $< $@

ascii: shift-add-start-done.json
	@$(ASCIIWAVE) --hscale=1 $<
