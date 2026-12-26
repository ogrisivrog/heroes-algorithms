"""Install the course SDK. Optionally prepare a separate game directory for testing."""
from pathlib import Path
from urllib.request import urlopen
from urllib.parse import quote
from zipfile import ZipFile
from io import BytesIO
from hashlib import sha256
import sys
import shutil

base = 'https://lms.skillfactory.ru/asset-v1:skillfactory+MIFIDEV-1sem+JUN2025+type@asset+block@'
def install(source, member, output, digest):
    dest = Path(output)
    if dest.exists() and sha256(dest.read_bytes()).hexdigest() == digest:
        return
    with urlopen(base + quote(source) + '.zip', timeout=60) as response:
        with ZipFile(BytesIO(response.read())) as archive:
            data = archive.read(member)
    if sha256(data).hexdigest() != digest:
        raise ValueError('Unexpected version: ' + member)
    dest.parent.mkdir(parents=True, exist_ok=True)
    dest.write_bytes(data)

sdk = 'libs/heroes_task_lib-1.0-SNAPSHOT.jar'
install('Проект_студента', 'heroes_student_task/' + sdk, sdk,
        '37c8e16e7bb808a6bf4b4d6456e42f808ff431844e63c0e3dfd73ae244dbc2d8')
if '--game' in sys.argv:
    game = 'Heroes Battle-1.0.0.jar'
    install('Готовая_игра', 'heroes/' + game, 'build/game/' + game,
            'b7f0ec868df57287debc2c6cb9c4c68de1422c0f8a634c03a69a63bb9c2987dc')
    Path('build/game/jars').mkdir(exist_ok=True)
    shutil.copy('dist/heroes-task.jar', 'build/game/jars/')
