$srcRoot = "C:\Users\Newbie\Documents\GitHub\GameHub\src\main\java"
$javaFiles = Get-ChildItem -Path $srcRoot -Filter *.java -Recurse

foreach ($file in $javaFiles) {
    $filePath = $file.FullName
    
    # Calculate package name
    $relativePath = $filePath.Substring($srcRoot.Length + 1)
    $dirPath = Split-Path $relativePath -Parent
    if ($dirPath -eq "") {
        $packageName = "com.gamehub"
    } else {
        $packageName = $dirPath.Replace("\", ".")
    }
    
    $content = Get-Content $filePath -Raw
    
    # Update or add package declaration
    if ($content -match "package\s+[\w\.]+;") {
        $content = $content -replace "package\s+[\w\.]+;", "package $packageName;"
    } elseif ($content -notmatch "package\s+") {
        $content = "package $packageName;`n" + $content
    }
    
    # Update imports
    $mappings = @{
        "com.gamehub.Main" = "com.gamehub.Main"
        "com.gamehub.Manager" = "com.gamehub.core.Manager"
        "com.gamehub.EnvConfig" = "com.gamehub.core.config.EnvConfig"
        "com.gamehub.DuplicateElementException" = "com.gamehub.core.exception.DuplicateElementException"
        "com.gamehub.NonExistObjectException" = "com.gamehub.core.exception.NonExistObjectException"
        "com.gamehub.StringTooShort" = "com.gamehub.core.exception.StringTooShort"
        "com.gamehub.UyMeLlameAmiMismoException" = "com.gamehub.core.exception.UyMeLlameAmiMismoException"
        "com.gamehub.JsonConvertible" = "com.gamehub.core.storage.JsonConvertible"
        "com.gamehub.JsonUtil" = "com.gamehub.core.storage.JsonUtil"
        "com.gamehub.ImageFormatter" = "com.gamehub.core.utils.ImageFormatter"
        "com.gamehub.SortTool" = "com.gamehub.core.utils.SortTool"
        "com.gamehub.User" = "com.gamehub.identity.domain.User"
        "com.gamehub.Game" = "com.gamehub.catalog.domain.Game"
        "com.gamehub.Genre" = "com.gamehub.catalog.domain.Genre"
        "com.gamehub.SteamHelper" = "com.gamehub.catalog.infrastructure.api.SteamHelper"
        "com.gamehub.IGDBHelper" = "com.gamehub.catalog.infrastructure.api.IGDBHelper"
        "com.gamehub.Post" = "com.gamehub.social.domain.Post"
        "com.gamehub.Feed" = "com.gamehub.social.domain.Feed"
        "com.gamehub.Achievement" = "com.gamehub.social.domain.Achievement"
        "com.gamehub.AchievType" = "com.gamehub.social.domain.AchievType"
        "com.gamehub.MainGUI" = "com.gamehub.ui.MainGUI"
        "com.gamehub.AchievementCellRender" = "com.gamehub.ui.AchievementCellRender"
        "com.gamehub.FriendsCellRender" = "com.gamehub.ui.FriendsCellRender"
        "com.gamehub.GameCellRender" = "com.gamehub.ui.GameCellRender"
        "com.gamehub.LoginGUI" = "com.gamehub.ui.auth.LoginGUI"
        "com.gamehub.GameGUI" = "com.gamehub.ui.library.GameGUI"
        "com.gamehub.LibraryGUI" = "com.gamehub.ui.library.LibraryGUI"
        "com.gamehub.ProfileGui" = "com.gamehub.ui.profile.ProfileGui"
    }

    foreach ($old in $mappings.Keys) {
        $new = $mappings[$old]
        # Replace imports
        $content = $content -replace "import\s+$old\s*;", "import $new;"
        # Also handle static imports
        $content = $content -replace "import\s+static\s+$old\.", "import static $new."
    }
    
    # Handle wildcard imports if any (unlikely based on instructions but good to have)
    # $content = $content -replace "import com.gamehub.\*;", "/* Check wildcard import */"

    Set-Content -Path $filePath -Value $content -NoNewline
}
