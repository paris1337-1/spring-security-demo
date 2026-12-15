# Практика — вариант №4

Жоба Practice2 негізінде. Жаңа мүмкіндік: GET /api/v2/orders/count (Basic Auth), ескі API өзгермеген. Порт 8085.

## IntelliJ IDEA
Open pom.xml; Maven Reload. Application конфигурациясында Environment variables: USER_PASSWORD=User12345!;ADMIN_PASSWORD=Admin12345! . Run. Браузерде http://localhost:8085 . Жаңа endpoint-ті PowerShell арқылы: `curl.exe -u user1:User12345! http://localhost:8085/api/v2/orders/count` . user1 үшін бастапқы count=2001; user2=1, admin=2002. Тесттер: src/test/java → Run All Tests немесе Maven панелі → Lifecycle → verify.

## GitHub Actions (нақты дәлелдеме)
Алдыңғы Practice2 жобасын main тармағына бастапқы commit ретінде жариялап, v1.0.0 тегін қойыңыз. Жаңа ZIP мазмұнын ci-versioning тармағына көшіріңіз (main үстіне емес). Командалар бұрынғы репозиторий түбірінде:
```
git checkout main
git tag v1.0.0
git push origin main --tags
git checkout -b ci-versioning
# Осы ZIP мазмұнын репозиторийге көшіріңіз
git add .
git commit -m "feat: add order count"
git push -u origin ci-versioning
```
Егер тег бұрыннан бар болса қайта құрмаңыз. GitHub → Compare & pull request → main. Actions → Architecture CI and SemVer → Build and run all tests, Calculate next version, Package versioned JAR. Күтілетін нұсқа v1.1.0, нақты нәтиже Actions-та тексеріледі. Artifacts бөлімінен JAR жүктеңіз. Есепке нақты PR сілтемесі және Actions скриншотын қосыңыз. Branch protection арқылы CI check міндетті болсын. CI автоматты Git тег жарияламайды; қабылданған релизге тегті қолмен қойыңыз.

Canary инфрақұрылымда орындалмайды, ADR-006 және Deployment диаграммасында жоспарланған. Нақты көп даналы жүйеге ортақ тұрақты сақтау қажет. Жергілікті Python SemVer сынағы орындалды; Maven және GitHub CI осы ортада орындалмады.
