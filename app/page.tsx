"use client";

import { useState, useRef, useEffect, FormEvent } from "react";
import { fetchBirthdayData } from "./actions";

export default function BarebonesWrapped() {
  const [step, setStep] = useState(0);
  const [dob, setDob] = useState("");
  const [loading, setLoading] = useState(false);
  
  // Data State
  const [apiData, setApiData] = useState<any>(null);
  const [weekdayData, setWeekdayData] = useState<{name: string, years: number[]}>({name: "", years: []});

  // Clock Refs
  const ageDisplayRef = useRef<HTMLSpanElement>(null);
  const animationFrameRef = useRef<number | null>(null);

  // Math logic for Weekday Pattern
  const calculateWeekdays = (birthStr: string) => {
    const birthDate = new Date(birthStr);
    const birthMonth = birthDate.getMonth();
    const birthDay = birthDate.getDate();
    const targetDay = birthDate.getDay();
    const dayName = birthDate.toLocaleDateString('en-US', { weekday: 'long' });

    let futureYears = [];
    let yearToTest = new Date().getFullYear(); // Start checking from current year onwards

    while (futureYears.length < 3) {
      yearToTest++;
      const testDate = new Date(yearToTest, birthMonth, birthDay);
      // Ensure we hit the exact month/day (vital for leap year babies)
      if (testDate.getMonth() === birthMonth && testDate.getDate() === birthDay) {
        if (testDate.getDay() === targetDay) {
          futureYears.push(yearToTest);
        }
      }
    }
    setWeekdayData({ name: dayName, years: futureYears });
  };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!dob) return;
    
    setLoading(true);
    calculateWeekdays(dob);
    
    const data = await fetchBirthdayData(dob);
    if (data) setApiData(data);
    
    setLoading(false);
    setStep(1); // Move to Step 1 (Clock)
  };

  // The Live Clock Loop (Only runs when step === 1)
  useEffect(() => {
    if (step === 1 && dob) {
      const birthTimestamp = new Date(dob).getTime();
      const MS_PER_YEAR = 1000 * 60 * 60 * 24 * 365.2425;

      const updateClock = () => {
        const decimalAge = (Date.now() - birthTimestamp) / MS_PER_YEAR;
        if (ageDisplayRef.current) {
          ageDisplayRef.current.innerText = decimalAge.toFixed(9);
        }
        animationFrameRef.current = requestAnimationFrame(updateClock);
      };
      
      updateClock();
    }

    // Cleanup function: kills the loop when you click "Next" to avoid memory leaks
    return () => {
      if (animationFrameRef.current) cancelAnimationFrame(animationFrameRef.current);
    };
  }, [step, dob]);

  return (
    <main className="min-h-screen bg-black text-white p-8 font-sans max-w-2xl mx-auto">
      
      {/* STEP 0: Input */}
      {step === 0 && (
        <form onSubmit={handleSubmit} className="flex flex-col space-y-4 pt-20">
          <h1 className="text-3xl font-bold">Enter your DOB</h1>
          <input 
            type="date" 
            value={dob}
            onChange={(e) => setDob(e.target.value)}
            className="p-4 bg-zinc-900 text-white rounded outline-none"
            required
          />
          <button type="submit" disabled={loading} className="bg-white text-black p-4 font-bold rounded disabled:opacity-50">
            {loading ? "Calculating Lifetime Data..." : "Generate"}
          </button>
        </form>
      )}

      {/* STEP 1: Live Age */}
      {step === 1 && (
        <div className="pt-20 space-y-4">
          <h2 className="text-xl text-zinc-400">Your Live Age</h2>
          <span ref={ageDisplayRef} className="text-5xl font-mono block">Loading...</span>
        </div>
      )}

      {/* STEP 2: Famous Births */}
      {step === 2 && apiData?.births && (
        <div className="pt-20 space-y-6">
          <h2 className="text-xl text-zinc-400">Shared Birthdays</h2>
          {apiData.births.map((person: any, i: number) => (
            // Added flex layout to put image next to text
            <div key={i} className="bg-zinc-900 p-4 rounded flex items-center space-x-4">
              {/* Image Display with Fallback */}
              {person.image ? (
                <img 
                  src={person.image} 
                  alt={person.name} 
                  className="w-20 h-20 rounded-full object-cover shrink-0 border-2 border-zinc-700" 
                />
              ) : (
                // A generic gray circle if no image exists
                <div className="w-20 h-20 rounded-full bg-zinc-800 shrink-0 flex items-center justify-center text-xs text-zinc-600">
                  No Pic
                </div>
              )}
              
              <div>
                <h3 className="font-bold text-xl">{person.name} ({person.year})</h3>
                {/* line-clamp-3 limits the bio length for a clean layout */}
                <p className="text-zinc-400 text-sm mt-1 line-clamp-3">{person.desc}</p>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* STEP 3: The Song */}
      {step === 3 && apiData?.song && (
        <div className="pt-20 space-y-4">
          <h2 className="text-xl text-zinc-400">#1 Song On Your Birth Week</h2>
          {apiData.song.image && <img src={apiData.song.image} alt="Album" className="w-64 h-64 rounded object-cover" />}
          <h1 className="text-3xl font-bold">{apiData.song.title}</h1>
          <p className="text-zinc-400">{apiData.song.artist}</p>
          {apiData.song.audio && <audio src={apiData.song.audio} controls autoPlay className="w-full mt-4" />}
        </div>
      )}

      {/* STEP 4: Weekday Pattern */}
      {step === 4 && (
        <div className="pt-20 space-y-4">
          <h2 className="text-xl text-zinc-400">The Weekday Pattern</h2>
          <p className="text-2xl font-bold">You were born on a {weekdayData.name}.</p>
          <p className="text-zinc-400">Your birthday will fall on a {weekdayData.name} again in these years:</p>
          <div className="flex space-x-4">
            {weekdayData.years.map((year, i) => (
              <span key={i} className="bg-white text-black font-bold px-4 py-2 rounded">{year}</span>
            ))}
          </div>
        </div>
      )}

      {/* NAVIGATION CONTROLS */}
      {step > 0 && (
        <div className="fixed bottom-0 left-0 w-full p-8 flex justify-between bg-black border-t border-zinc-900">
          <button 
            onClick={() => setStep(s => Math.max(0, s - 1))}
            className="text-zinc-400 hover:text-white"
          >
            ← Previous
          </button>
          
          {step < 4 ? (
            <button 
              onClick={() => setStep(s => s + 1)}
              className="bg-white text-black px-6 py-2 font-bold rounded"
            >
              Next Step →
            </button>
          ) : (
            <button 
              onClick={() => setStep(0)}
              className="text-zinc-400"
            >
              Start Over
            </button>
          )}
        </div>
      )}

    </main>
  );
}