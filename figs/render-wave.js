'use strict';

const fs = require('node:fs');
const wavedrom = require('wavedrom');
const onml = require('onml');
const skins = require('wavedrom/skins/default.js');

const [input, output] = process.argv.slice(2);
if (!input || !output) {
  console.error('usage: node render-wave.js INPUT.json OUTPUT.svg');
  process.exit(2);
}

const source = JSON.parse(fs.readFileSync(input, 'utf8'));
// The clock lane uses half-cycle samples with a literal '1' at each rising edge.
const clock = source.signal.find(signal => signal.name === 'clock');
// WaveDrom splits the labels on whitespace, so use a zero-width placeholder.
const blank = '\u200b';
let edge = 0;
const ticks = Array.from(clock.wave, level => level === '1' ? `E${++edge}` : blank);
ticks.push(blank); // WaveDrom also labels the boundary after the final sample.
// Keep WaveDrom's appended tick offset separate from the final placeholder.
source.head = { tick: `${ticks.join(' ')} ` };

const svg = onml.s(wavedrom.renderAny(0, source, skins));
fs.writeFileSync(output, `${svg}\n`);
