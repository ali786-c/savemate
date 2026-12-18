const fs = require('fs');
const html = fs.readFileSync('x2response.json', 'utf16le');

const matches = html.match(/data-fquality="([^"]+)"/g);
console.log("Found Qualities:");
if (matches) {
    matches.forEach(m => console.log(m));
} else {
    console.log("No data-fquality found");
}

const allLinks = html.match(/href="([^"]+)"/g);
console.log("\nAll HREFs:");
if (allLinks) {
    allLinks.forEach(m => console.log(m));
}
