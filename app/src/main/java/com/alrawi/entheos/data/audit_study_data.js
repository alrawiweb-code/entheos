const fs = require('fs');
const content = fs.readFileSync('c:/Users/Unleashed/Desktop/Work/Alrawi/Entheos/app/src/main/java/com/alrawi/entheos/data/StudyData.kt', 'utf8');

const lines = content.split('\n');
let inTripleQuote = false;
let startLine = -1;

for (let i = 0; i < lines.length; i++) {
    const line = lines[i];
    
    // Check for start of MindCard with triple quote
    if (line.includes('MindCard(') && line.includes('"""')) {
        inTripleQuote = true;
        startLine = i + 1;
    }
    
    // Check for triple quote inside a string that might be an error
    if (inTripleQuote) {
        // Find if triple quote exists in the middle of the line (premature end)
        // or if it ends with single quote + paren
        if (line.includes('\"""')) {
            console.log(`Potential premature end at line ${i + 1}: ${line.trim()}`);
        }
        
        // If line ends with "), and we haven't seen """), it's likely broken
        if (line.trim().endsWith('"),') && !line.includes('"""')) {
            console.log(`Likely missing triple quote at line ${i + 1}: ${line.trim()}`);
            inTripleQuote = false;
        }
        
        if (line.includes('""")')) {
            inTripleQuote = false;
        }
    }
}
