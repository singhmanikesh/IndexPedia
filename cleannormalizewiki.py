import bz2
import json
import re
from lxml import etree
import mwparserfromhell
import os

INPUT_FILE = "simplewiki-latest-pages-articles.xml.bz2"
OUTPUT_FILE = "simplewiki_document.json"
BATCH_SIZE = 5000
OUTPUT_DIR = "json_files"

def clean_wiki_markup(text):
    if not text:
        return ""
    wikicode = mwparserfromhell.parse(text)
    cleaned = wikicode.strip_code(normalize=True, collapse=True)
    cleaned = cleaned.lower()
    cleaned = re.sub(r'\s+', ' ', cleaned)
    return cleaned.strip()

def process_wiki_dump():
    doc_id = 0
    documents = []

    with bz2.open(INPUT_FILE, 'rb') as file:
        context = etree.iterparse(file, events=('end',), tag='{*}page')

        for _, elem in context:
            title_elem = elem.find('{*}title')
            text_elem = elem.find('.//{*}text')

            title = title_elem.text if title_elem is not None else ""
            text = text_elem.text if text_elem is not None else ""

            # Skip redirects
            if not text or text.lower().startswith("#redirect"):
                elem.clear()
                continue

            # Skip non-main namespace (e.g., Category:, User:, Template:)
            if ":" in title:
                elem.clear()
                continue

            cleaned_text = clean_wiki_markup(text)
            if cleaned_text:
                doc_id += 1
                documents.append({
                    "id": doc_id,
                    "title": title,
                    "text": cleaned_text
                })

            # Save batch
            if len(documents) >= BATCH_SIZE:
                save_batch(documents, doc_id)
                documents.clear()

            elem.clear()
            while elem.getprevious() is not None:
                del elem.getparent()[0]

    # Save leftover docs
    if documents:
        save_batch(documents, doc_id)

def save_batch(documents, doc_id):
    os.makedirs(OUTPUT_DIR, exist_ok=True)
    base_filename = OUTPUT_FILE.replace(".json", f"_{doc_id}.json")
    full_path = os.path.join(OUTPUT_DIR, base_filename)
    with open(full_path, 'w', encoding='utf-8') as f:
        json.dump(documents, f, ensure_ascii=False)
    print(f"Saved {len(documents)} docs to {full_path}")

if __name__ == "__main__":
    process_wiki_dump()
