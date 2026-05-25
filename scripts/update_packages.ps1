$basePath = "C:\Users\Newbie\Documents\GitHub\GameHub\src\main\java"
Get-ChildItem -Path $basePath -Filter *.java -Recurse | ForEach-Object {
    $relativePath = $_.DirectoryName.Substring($basePath.Length + 1)
    $newPackage = $relativePath.Replace('\', '.')
    $content = Get-Content $_.FullName
    $content[0] = "package $newPackage;"
    $content | Set-Content $_.FullName
}
