import urllib.request
import json

API_KEY = "AIzaSyDqTT3ckZTu7Ol2T2dAExaIGgBhYHprC4c"
MODELS_TO_TEST = [
    "models/gemini-1.5-flash",
    "models/gemini-1.5-flash-001",
    "models/gemini-1.5-flash-8b",
    "models/gemini-flash-latest" 
]

data = {
    "contents": [{
        "parts":[{
            "text": "Hello, just confirm you are working."
        }]
    }]
}

with open("model_test_results.txt", "w", encoding="utf-8") as f:
    for MODEL in MODELS_TO_TEST:
        print(f"\n--- Testing Model: {MODEL} ---")
        f.write(f"\n--- Testing Model: {MODEL} ---\n")
        URL = "https://generativelanguage.googleapis.com/v1beta/" + MODEL + ":generateContent?key=" + API_KEY
        try:
            req = urllib.request.Request(URL, data=json.dumps(data).encode('utf-8'), headers={'Content-Type': 'application/json'})
            with urllib.request.urlopen(req) as response:
                result = json.loads(response.read().decode('utf-8'))
                print(f"✅ SUCCESS: {MODEL} is working!")
                f.write(f"✅ SUCCESS: {MODEL} is working!\n")
                try:
                     snippet = result['candidates'][0]['content']['parts'][0]['text'][:50] + "..."
                     print("Response: " + snippet)
                     f.write("Response: " + snippet + "\n")
                except:
                     pass
        except Exception as e:
            print(f"❌ FAILED: {MODEL}")
            f.write(f"❌ FAILED: {MODEL}\n")
            if hasattr(e, 'read'):
                 try:
                    err = e.read().decode('utf-8')
                    print(err)
                    f.write(err + "\n")
                 except:
                    print(str(e))
                    f.write(str(e) + "\n")
            else:
                print(str(e))
                f.write(str(e) + "\n")


