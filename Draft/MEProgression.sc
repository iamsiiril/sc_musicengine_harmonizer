MEProgression {
	var <voiceNum = 4;
	var <>durations;
	var <chords;

	*new { |input| ^super.new.init(input) }

	//*initClass { ^super.initClass }

	init { |newI|

		"newI: %".format(newI).postln;

		case
		{ newI.isInteger } {
			chords = Array.new(newI);
		}
		{ newI.isArray } {
			chords = MEProgression.harmonize(newI, voiceNum);
		} {
			Error("% is not a valid input.".format(newI)).throw;
		};

		^this;
	}

	*with { |... meChords|
		var newR = this.new(meChords.size);

		meChords.do { |c| newR.add(c) };

		^newR;
	}

	/****************************************************************************************/

	*harmonize { |prog, vNum, firstChord=nil|
		var harmony = Array(prog.size);
		var temp;

		prog.do { |c, i|
			temp = if (i == 0) {
				if (firstChord.notNil) {
					firstChord;
				} {
					MEChord(
						c,
						prevChord: nil,
						ruleProf: nil,
						voiceNum: vNum,
					).chords.choose;
				};
			} {
				MEChord(
					c,
					prevChord: harmony[i - 1],
					ruleProf: [
						enforceChordPosition: false,
						enforceUnisonProhibition: false
					],
					voiceNum: vNum
				).chord;
			};
			harmony.add(temp);
		};
		^harmony;
	}

	/****************************************************************************************/

	*sustainCommonTones { |voice, dur, tempV, tempD, temp, i|
		var size;

		case
		{ i == voice.size } {
			temp.add(tempV);
			temp.add(tempD);
		}
		{ i > 0 } {
			if (voice[i] != voice[i - 1]) {
				tempV.add(voice[i].deepCopy);
				tempD.add(dur[i]);
				MEProgression.sustainCommonTones(voice, dur, tempV, tempD, temp, i + 1);
			} {
				size = tempD.size;
				tempD[size - 1] = tempD[size - 1] + dur[i];
				MEProgression.sustainCommonTones(voice, dur, tempV, tempD, temp, i + 1);
			}
		}
		{ i == 0 } {
			tempV.add(voice[i].deepCopy);
			tempD.add(dur[i]);
			MEProgression.sustainCommonTones(voice, dur, tempV, tempD, temp, i + 1);
		};
	}

	voices {
		var voices = Array.new(this.voiceNum);
		var tempV, tempD, temp, prog;

		prog = this.chords.flop;

		prog.do { |v|

			tempV = Array.new(v.size);
			tempD = Array.new(v.size);
			temp  = Array.new(2);
			MEProgression.sustainCommonTones(v, this.dur, tempV, tempD, temp, 0);

			temp[0].do { |n, i| n.set(\dur, temp[1][i]) };

			voices.add(MENoteRange.with(nil, *temp[0]));
		};
		^this.species.with(*voices);
	}

	/****************************************************************************************/

	printOn { |stream|
		stream << "MEProgression :\n";
		stream << "[\n";
		this.chords.do { |c|
			stream << "\t" << c.join("\t") << "\n";
		};
		stream << "]";
	}

	/****************************************************************************************/

	hash {
		var hash = this.species.hash;
		this.do { |n| hash.bitXor(n.hash) };
		^hash;
	}

	/****************************************************************************************/

	species { ^this.class }

	/****************************************************************************************/

	at { |index| ^this.chords.at(index) }

	/****************************************************************************************/

	size { ^chords.size }

	/****************************************************************************************/

	put { |index, item| chords.put(index, item) }

	/****************************************************************************************/

	add { |item| chords.add(item) }

	/****************************************************************************************/

	reverse {
		var newR = Array.new(this.size);

		this.reverseDo { |n| newR.add(n) };

		^this.species.with(*newR);
	}

	/****************************************************************************************/

	do { |function|
		var size = this.size - 1;
		var i = 0;

		while { i <= size } {
			function.value(this.chords[i], i);
			i = i + 1;
		};
	}

	/****************************************************************************************/

	reverseDo { |function|
		var j = this.size - 1;
		var i = 0;

		while { j >= 0 } {
			function.value(this[j], i);
			j = j - 1;
			i = i + 1;
		};
	}

	/****************************************************************************************/

	dur { ^if (this.durations.isNil) { Array.fill(this.size, { 1 }) } { this.durations } }
}