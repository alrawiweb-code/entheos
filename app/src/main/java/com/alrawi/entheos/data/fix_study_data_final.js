const fs = require('fs');
const path = 'c:/Users/Unleashed/Desktop/Work/Alrawi/Entheos/app/src/main/java/com/alrawi/entheos/data/StudyData.kt';
let content = fs.readFileSync(path, 'utf8');

// Fix Line 544
// We'll use a more flexible regex to handle potential character encoding oddities
content = content.replace(/The ego \(called Ahamkara .* "I-maker\\\"""\) is the mechanism that creates and maintains this individual identity\. It's not evil .* but it's based on a misidentification\.\\n\\nAnalogy: .* An actor playing a beggar onstage may be completely convincing .* even moved by the character's suffering\. But offstage, he's still the actor\. Jiva is the character; Atman is the actor\."\),/, (match) => {
    return match
        .replace(/\\\"\"\"/, '"')
        .replace(/\"\),$/, '"""),')
        .replace(/\\n\\nAnalogy:/, '\n\nAnalogy:');
});

// Fix Line 745
content = content.replace(/A \(like the "a" in "ah\\\"""\)/, 'A (like the "a" in "ah")');

// Fix Line 746
content = content.replace(/U \(like \\\"oo\\\" in \\\"moon\\\"\)/, 'U (like "oo" in "moon")');

// Fix Line 750
content = content.replace(/When you chant AUM slowly and mindfully, you're not just making a sound .* you're tracing the full spectrum of consciousness, from its most expressed forms back to its source\.\\n\\nAnalogy: .* AUM is like a wave: it rises \(A\), crests \(U\), falls \(M\), and returns to the stillness of the ocean\. The ocean was always there\."\),/, (match) => {
    return match
        .replace(/\"\),$/, '"""),')
        .replace(/\\n\\nAnalogy:/, '\n\nAnalogy:');
});

fs.writeFileSync(path, content, 'utf8');
console.log("Fixes applied successfully.");
