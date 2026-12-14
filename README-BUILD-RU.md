# Сборка VERTPunish в GitHub Actions

## Как получить JAR
1. Создай новый пустой репозиторий на GitHub.
2. Загрузи в репозиторий **содержимое папки `VERT-Punish`** (файлы `pom.xml`, папку `src` и папку `.github`). Не загружай ZIP целиком внутрь репозитория.
3. Открой вкладку **Actions** и дождись завершения workflow **Build VERTPunish**.
4. Открой завершившийся запуск workflow. Внизу страницы в разделе **Artifacts** скачай `VERTPunish-Paper-1.21.11`.
5. Распакуй скачанный архив. Внутри будет `VERT-Punish-1.0.0.jar`.
6. Загрузи JAR в `plugins` на сервере Paper 1.21.11 и перезапусти сервер.

Для ручного запуска сборки: **Actions → Build VERTPunish → Run workflow**.

Требуется Java 21. Плагин использует Paper API и команды EssentialsX, поэтому EssentialsX должен быть установлен на сервере. После первого запуска настройки появятся в `plugins/VERTPunish/config.yml`.
