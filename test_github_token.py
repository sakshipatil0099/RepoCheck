import urllib.request
import urllib.error
import json

# The token as seen in the user's Constants.java update
GITHUB_TOKEN = "ghp_j6exZQXhIMNgepEQEH12itCoaWVB5j0rSkp"
URL = "https://api.github.com/user"

print(f"Testing GitHub Token: {GITHUB_TOKEN}")

try:
    req = urllib.request.Request(URL)
    req.add_header('Authorization', f'token {GITHUB_TOKEN}')
    req.add_header('Accept', 'application/vnd.github.v3+json')
    req.add_header('User-Agent', 'RepoCheck-Tester')

    with urllib.request.urlopen(req) as response:
        if response.getcode() == 200:
            print("✅ SUCCESS: GitHub Token is VALID!")
            data = json.loads(response.read().decode('utf-8'))
            print(f"User: {data.get('login')}")
            print(f"Scope: {response.getheader('X-OAuth-Scopes')}")
        else:
            print(f"❌ FAILED: Response Code {response.getcode()}")

except urllib.error.HTTPError as e:
    print(f"❌ FAILED: HTTP {e.code} - {e.reason}")
    print(f"Headers: {e.headers}")
    try:
        error_body = e.read().decode('utf-8')
        print(f"Body: {error_body}")
    except:
        pass
except Exception as e:
    print(f"❌ ERROR: {e}")
