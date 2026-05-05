import xml.etree.ElementTree as ET
import re
import os

def parse_android_strings(file_path):
    if not os.path.exists(file_path):
        return {}
    try:
        tree = ET.parse(file_path)
        root = tree.getroot()
        strings = {}
        for child in root:
            if child.tag == 'string':
                name = child.attrib.get('name')
                value = child.text
                if value is None:
                    # Handle cases where value might be in CDATA or sub-elements
                    value = "".join(child.itertext())
                strings[name] = value
        return strings
    except Exception as e:
        print(f"Error parsing {file_path}: {e}")
        return {}

def parse_ios_strings(file_path):
    if not os.path.exists(file_path):
        return {}
    strings = {}
    # Regex to match "key" = "value";
    pattern = re.compile(r'"([^"]+)"\s*=\s*"([^"]+)"\s*;')
    with open(file_path, 'r', encoding='utf-8') as f:
        for line in f:
            match = pattern.search(line)
            if match:
                key, value = match.groups()
                strings[key] = value
    return strings

def find_hardcoded_strings(directory):
    hardcoded = []
    # Broad regex for any string literal "..."
    string_literal_pattern = re.compile(r'"([^"%\n\\]{2,})"')
    # XML android:text="..." where it's not @string/
    xml_text_pattern = re.compile(r'android:text="([^@][^"]*)"')

    # False positives to ignore
    ignore_keywords = {
        'id', 'name', 'key', 'tag', 'type', 'format', 'color', 'size', 'weight',
        'http', 'https', 'geo:', 'package:', 'market:', 'tel:', 'whatsapp:',
        'yyyy', 'MM', 'dd', 'HH', 'mm', 'ss', 'UTF-8', 'ISO-8859-1',
        'Select *', 'SELECT', 'INSERT', 'UPDATE', 'DELETE', 'WHERE', 'FROM',
        'content_type', 'multipart/form-data', 'application/json'
    }

    for root, dirs, files in os.walk(directory):
        for file in files:
            if file.endswith(('.kt', '.java', '.xml')):
                file_path = os.path.join(root, file)
                if 'res/values' in file_path:
                    continue
                
                try:
                    with open(file_path, 'r', encoding='utf-8', errors='ignore') as f:
                        content = f.read()
                        # Strip comments to avoid false positives in comments
                        content = re.sub(r'//.*', '', content)
                        content = re.sub(r'/\*.*?\*/', '', content, flags=re.DOTALL)
                        
                        lines = content.splitlines()
                        for i, line in enumerate(lines):
                            if file.endswith('.xml'):
                                matches = xml_text_pattern.findall(line)
                            else:
                                matches = string_literal_pattern.findall(line)
                            
                            for val in matches:
                                val_clean = val.strip()
                                # Filter
                                if not val_clean: continue
                                if len(val_clean) < 2: continue
                                if val_clean[0].isdigit() and val_clean[-1].isdigit() and ' ' not in val_clean: continue # Likely version or date
                                if any(k in val_clean for k in ignore_keywords): continue
                                if re.match(r'^[a-z0-9_.]+$', val_clean) and '_' in val_clean: continue # Likely internal key or field
                                
                                # Heuristic for UI text: has spaces, or starts with Uppercase, or is a known common word
                                if ' ' in val_clean or val_clean[0].isupper() or len(val_clean) > 8:
                                    hardcoded.append({
                                        'file': file_path,
                                        'line': i + 1,
                                        'value': val_clean
                                    })
                except Exception as e:
                    print(f"Error reading {file_path}: {e}")
    return hardcoded

def match_ios(english_value, ios_en, ios_ar):
    if not english_value: return "", "", "No match"
    
    clean_en_val = english_value.lower().strip()
    
    # 1. Exact match
    for key, val in ios_en.items():
        if val.lower().strip() == clean_en_val:
            return key, ios_ar.get(key, ""), "High"
            
    # 2. Substring match (longer reference values first)
    sorted_ios_keys = sorted(ios_en.keys(), key=lambda k: len(ios_en[k]), reverse=True)
    for key in sorted_ios_keys:
        ref_val = ios_en[key].lower().strip()
        if len(ref_val) > 4:
            if ref_val in clean_en_val or clean_en_val in ref_val:
                return key, ios_ar.get(key, ""), "Medium"
        
    return "", "", "No match"

# Paths
android_en_path = 'app/src/main/res/values/strings.xml'
android_ar_path = 'app/src/main/res/values-ar/strings.xml'
ios_en_path = 'reference/ios-strings/Localizable_en.strings'
ios_ar_path = 'reference/ios-strings/Localizable_ar.strings'
src_dir = 'app/src/main'

# Parse
android_en = parse_android_strings(android_en_path)
android_ar = parse_android_strings(android_ar_path)
ios_en = parse_ios_strings(ios_en_path)
ios_ar = parse_ios_strings(ios_ar_path)

report = []

# A. Missing Arabic translations
# Sort keys to have consistent output
sorted_android_keys = sorted(android_en.keys())
for key in sorted_android_keys:
    val = android_en[key]
    if key not in android_ar:
        ios_key, ios_val_ar, confidence = match_ios(val, ios_en, ios_ar)
        report.append({
            'source': 'strings.xml',
            'key_text': key,
            'en_val': val,
            'ios_key': ios_key,
            'ios_ar': ios_val_ar,
            'rec_key': key,
            'confidence': confidence,
            'notes': 'Missing in values-ar/strings.xml'
        })

# B. Hardcoded English text
hardcoded = find_hardcoded_strings(src_dir)
for item in hardcoded:
    ios_key, ios_val_ar, confidence = match_ios(item['value'], ios_en, ios_ar)
    
    # Suggest a key name
    rec_key = item['value'].lower().replace(' ', '_')
    rec_key = re.sub(r'[^a-z0-9_]', '', rec_key)
    if len(rec_key) > 30:
        rec_key = rec_key[:30]
    
    report.append({
        'source': os.path.relpath(item['file'], src_dir),
        'key_text': f"L{item['line']}: {item['value']}",
        'en_val': item['value'],
        'ios_key': ios_key,
        'ios_ar': ios_val_ar,
        'rec_key': rec_key,
        'confidence': confidence,
        'notes': 'Hardcoded in code'
    })

# Output report
print("Android source | Android key/text | Android English value | iOS English key | iOS Arabic value | Recommended Android key | Confidence | Notes")
print("---|---|---|---|---|---|---|---")
for r in report:
    # Escape pipes in values
    en_val = r['en_val'].replace('|', '\\|')
    ios_ar_val = r['ios_ar'].replace('|', '\\|')
    print(f"{r['source']} | {r['key_text']} | {en_val} | {r['ios_key']} | {ios_ar_val} | {r['rec_key']} | {r['confidence']} | {r['notes']}")
