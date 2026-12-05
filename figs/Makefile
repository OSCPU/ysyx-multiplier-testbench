.DEFAULT_GOAL := svg
.DELETE_ON_ERROR:

NODE ?= node
ASCIIWAVE ?= asciiwave

WAVES := shift-add-start-done accum
SVGS := $(addsuffix .svg,$(WAVES))

.PHONY: svg ascii ascii-accum
svg: $(SVGS)

$(SVGS): %.svg: %.json render-wave.js package-lock.json Makefile
	$(NODE) render-wave.js $< $@

ascii: shift-add-start-done.json
	@$(ASCIIWAVE) --hscale=1 $<

ascii-accum: accum.json
	@$(ASCIIWAVE) --hscale=1 $<
