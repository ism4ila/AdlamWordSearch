import wave
import struct
import math
import os

def generate_tone(filename, freqs_durations, sample_rate=44100):
    os.makedirs(os.path.dirname(filename), exist_ok=True)
    with wave.open(filename, 'w') as wav_file:
        wav_file.setnchannels(1)
        wav_file.setsampwidth(2)
        wav_file.setframerate(sample_rate)
        
        for freq, duration in freqs_durations:
            num_samples = int(sample_rate * duration)
            for i in range(num_samples):
                # Envelope (fade in/out) to avoid clicks
                envelope = 1.0
                fade_samples = 400
                if i < fade_samples: 
                    envelope = i / fade_samples
                elif i > num_samples - fade_samples: 
                    envelope = (num_samples - i) / fade_samples
                
                t = float(i) / sample_rate
                # Synth: Sine wave mixed with a bit of triangle for a softer "UI" feel
                sine = math.sin(2.0 * math.pi * freq * t)
                value = int(32767.0 * 0.5 * envelope * sine)
                
                data = struct.pack('<h', value)
                wav_file.writeframesraw(data)

# Click: A very short, crisp 'pop'
generate_tone('app/src/main/res/raw/click.wav', [(600, 0.05)])

# Success: A pleasant ascending 2-note chime (C5 -> G5)
generate_tone('app/src/main/res/raw/success.wav', [(523.25, 0.1), (783.99, 0.3)])

# Victory: A triumphant C major arpeggio (C5 -> E5 -> G5 -> C6)
generate_tone('app/src/main/res/raw/victory.wav', [(523.25, 0.15), (659.25, 0.15), (783.99, 0.15), (1046.50, 0.6)])

print("Sound files successfully generated in app/src/main/res/raw")
