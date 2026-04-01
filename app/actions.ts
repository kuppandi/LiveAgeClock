"use server";

export async function fetchBirthdayData(dob: string) {
  try {
    const date = new Date(dob);
    
    // --- 1. WIKIPEDIA BIRTHS ---
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const wikiUrl = `https://en.wikipedia.org/api/rest_v1/feed/onthisday/births/${month}/${day}`;
    
    const wikiRes = await fetch(wikiUrl);
    const wikiData = await wikiRes.json();
    
    // Fame Heuristic: Sorts by whether they have an image, then bio length
    const births = wikiData.births ? wikiData.births
      .sort((a: any, b: any) => {
        const aScore = (a.pages[0]?.thumbnail ? 1000 : 0) + (a.pages[0]?.extract?.length || 0);
        const bScore = (b.pages[0]?.thumbnail ? 1000 : 0) + (b.pages[0]?.extract?.length || 0);
        return bScore - aScore; // Descending order
      })
      .slice(0, 3) // Top 3
      .map((b: any) => ({
        // Wikipedia names often look like "Donald Trump, 45th US President"
        // .split(',')[0] gives us just "Donald Trump"
        name: b.text.split(',')[0], 
        year: b.year,
        desc: b.pages[0]?.extract || "A notable historical figure.",
        // Grab the specific thumbnail source URL
        image: b.pages[0]?.thumbnail?.source || null 
      })) : [];


    // --- 2. BILLBOARD / ITUNES SONG ---
    const dayOfWeek = date.getUTCDay();
    const diff = dayOfWeek === 6 ? 0 : dayOfWeek + 1;
    date.setUTCDate(date.getUTCDate() - diff);
    const chartDate = date.toISOString().split('T')[0];

    const bbUrl = `https://raw.githubusercontent.com/mhollingshead/billboard-hot-100/main/date/${chartDate}.json`;
    const bbRes = await fetch(bbUrl);
    let song = null;
    
    if (bbRes.ok) {
      const bbData = await bbRes.json();
      const topSong = bbData.data[0];
      
      const itunesUrl = `https://itunes.apple.com/search?term=${encodeURIComponent(topSong.song + " " + topSong.artist)}&media=music&limit=1`;
      const itunesRes = await fetch(itunesUrl);
      const itunesData = await itunesRes.json();
      const track = itunesData.results[0];

      song = {
        title: topSong.song,
        artist: topSong.artist,
        image: track?.artworkUrl100 ? track.artworkUrl100.replace('100x100bb', '600x600bb') : null,
        audio: track?.previewUrl || null
      };
    }

    return { births, song };

  } catch (error) {
    console.error("Data fetch failed:", error);
    return null;
  }
}