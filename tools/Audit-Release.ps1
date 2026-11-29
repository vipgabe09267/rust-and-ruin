param([string]$Jar)
$ErrorActionPreference='Stop'
$projectRoot=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$versionMatch=[regex]::Match([IO.File]::ReadAllText((Join-Path $projectRoot 'gradle.properties')),'(?m)^mod_version=([A-Za-z0-9][A-Za-z0-9.+_-]*)\r?$')
if(!$versionMatch.Success){throw 'Missing or invalid mod_version in gradle.properties'}
$releaseVersion=$versionMatch.Groups[1].Value
if(!$Jar){$Jar=Join-Path $projectRoot "build/libs/rust-and-ruin-$releaseVersion.jar"}
Add-Type -AssemblyName System.IO.Compression.FileSystem
Add-Type -AssemblyName System.Drawing
$wrapperHash=(Get-FileHash -LiteralPath (Join-Path $projectRoot 'gradle/wrapper/gradle-wrapper.jar') -Algorithm SHA256).Hash
if($wrapperHash-ne'AD16BCA46CB71BB5887C546860D93992AEEE35C1FDAF4A242B0A612375D937E0'){throw 'Wrapper JAR differs from official Gradle 8.14.8 checksum'}
$properties=[IO.File]::ReadAllText((Join-Path $projectRoot 'gradle/wrapper/gradle-wrapper.properties'))
if(!$properties.Contains('distributionUrl=https\://services.gradle.org/distributions/gradle-8.14.8-bin.zip')-or !$properties.Contains('distributionSha256Sum=94da89692fc3ca6d2d0ce6bb48548762ea0f1897ba444286f5c7f3759c7af651')){throw 'Gradle 8.14.8 distribution URL or checksum differs from the verified pin'}
$archive=[IO.Compression.ZipFile]::OpenRead([IO.Path]::GetFullPath($Jar))
function Read-JsonEntry($name){$entry=$archive.GetEntry($name);if(!$entry){throw "Missing $name"};$reader=[IO.StreamReader]::new($entry.Open());try{return($reader.ReadToEnd()|ConvertFrom-Json)}finally{$reader.Dispose()}}
try {
    $entryNames=[Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
    foreach($entry in $archive.Entries){
        if(!$entryNames.Add($entry.FullName)){throw "Duplicate archive entry: $($entry.FullName)"}
        if($entry.FullName.StartsWith('/')-or$entry.FullName-match'^[A-Za-z]:'-or$entry.FullName.Contains('\')-or($entry.FullName-split'/')-contains'..'){throw "Unsafe archive path: $($entry.FullName)"}
        if($entry.FullName-match'(^|/)(\.env|credentials|id_rsa|\.git)(/|$)' -or $entry.FullName-match'^(mezz/|me/shedaniel/|dev/architectury/|com/tetanusmod/test/)'){throw "Private/development content bundled: $($entry.FullName)"}
    }
    $meta=Read-JsonEntry 'fabric.mod.json'
    if($meta.id-ne'tetanusmod'-or$meta.version-ne$releaseVersion){throw 'Unexpected mod identity/version'}
    if(@($meta.depends.PSObject.Properties).Count-ne 4){throw 'Missing required runtime dependency declarations'}
    $extra=@($meta.depends.PSObject.Properties.Name|Where-Object {$_-notin@('fabricloader','fabric-api','minecraft','java')})
    if($extra.Count){throw 'Unexpected mandatory mod dependencies'}
    foreach($name in @('tetanus_vaccine','protective_gloves','field_guide')){
        $null=Read-JsonEntry "assets/tetanusmod/models/item/$name.json"
        $null=Read-JsonEntry "data/tetanusmod/recipes/$name.json"
        if(!$archive.GetEntry("assets/tetanusmod/textures/item/$name.png")){throw "Missing $name texture"}

    }
    if(!$archive.GetEntry('assets/tetanusmod/textures/mob_effect/tetanus_resistance.png')){throw 'Missing resistance icon'}
    $resourceRoot=Join-Path $projectRoot 'src/main/resources'
    $resources=@(Get-ChildItem -LiteralPath $resourceRoot -Recurse -File)
    foreach($resource in $resources) {
        $name=$resource.FullName.Substring($resourceRoot.Length+1).Replace('\','/')
        $entry=$archive.GetEntry($name)
        if(!$entry){throw "Source resource missing from JAR: $name"}
        if($name-in@('fabric.mod.json','tetanus.mixins.json')) {
            $sourceJson=[IO.File]::ReadAllText($resource.FullName)
            if($name-eq'fabric.mod.json'){$sourceJson=$sourceJson.Replace('${version}',$releaseVersion)}
            $expected=$sourceJson|ConvertFrom-Json
            $actual=Read-JsonEntry $name
            if($name-eq'tetanus.mixins.json') {
                if($actual.refmap-ne'rust-and-ruin-refmap.json'-or!$archive.GetEntry($actual.refmap)){throw 'Missing or unexpected remapped mixin references'}
                $actual.PSObject.Properties.Remove('refmap')
            }
            if(($expected|ConvertTo-Json -Compress -Depth 40)-cne($actual|ConvertTo-Json -Compress -Depth 40)){throw "Stale processed metadata: $name"}
        }else {
            $hash=[Security.Cryptography.SHA256]::Create();$stream=$entry.Open()
            try{$packaged=[BitConverter]::ToString($hash.ComputeHash($stream)).Replace('-','')}
            finally{$stream.Dispose();$hash.Dispose()}
            if($packaged-ne(Get-FileHash -LiteralPath $resource.FullName -Algorithm SHA256).Hash){throw "Stale or altered packaged resource: $name"}
        }
    }
    foreach($entry in $archive.Entries|Where-Object FullName -like '*.png') {
        $stream=$entry.Open()
        try {
            $bitmap=[Drawing.Bitmap]::new($stream)
            try {
                if($entry.FullName-match'^assets/tetanusmod/textures/(item|mob_effect)/') {
                    for($x=0;$x-lt$bitmap.Width;$x++){if($bitmap.GetPixel($x,0).A-or$bitmap.GetPixel($x,$bitmap.Height-1).A){throw "Clipped packaged sprite: $($entry.FullName)"}}
                    for($y=0;$y-lt$bitmap.Height;$y++){if($bitmap.GetPixel(0,$y).A-or$bitmap.GetPixel($bitmap.Width-1,$y).A){throw "Clipped packaged sprite: $($entry.FullName)"}}
                }
            }finally{$bitmap.Dispose()}
        }finally{$stream.Dispose()}
    }
    foreach($name in @('iron_spear','rusted_iron_block','bear_trap','trap_reset_tool','barbed_wire','medic_cabinet','rabies_vaccine','veterinary_kit')){$null=Read-JsonEntry "data/tetanusmod/recipes/$name.json"}
    $arrow=Read-JsonEntry 'data/tetanusmod/recipes/tetanized_arrow.json'
    if($arrow.type-ne'tetanusmod:rust_arrows'){throw 'Arrow recipe is not batch smithing'}
    $bases=Read-JsonEntry 'data/tetanusmod/tags/blocks/tetanized_beacon_base_blocks.json'
    if(@($bases.values).Count-ne 1-or$bases.values[0]-ne'tetanusmod:rusted_iron_block'){throw 'Incorrect special beacon base materials'}
    foreach($name in @('why_did_i_do_that','beacon_placed','beacon_full','shield_protection','glove_protection','rabies','rabies_cured','antitoxin','trap_reset','spear','variant_egg','rust_arrows','medic','clinic','clean_bill_of_health','supply_run')){$null=Read-JsonEntry "data/tetanusmod/advancements/$name.json"}
    foreach($name in @('rabies','rabies_resistance','disoriented')){if(!$archive.GetEntry("assets/tetanusmod/textures/mob_effect/$name.png")){throw "Missing expansion effect icon: $name"}}
    if(!$archive.GetEntry('data/tetanusmod/structures/village/clinic.nbt')-or!$archive.GetEntry('assets/tetanusmod/textures/entity/villager/profession/medic.png')){throw 'Clinic or medic artwork missing'}
    foreach($resource in @('data/tetanusmod/structures/workshop.nbt','data/tetanusmod/worldgen/structure/workshop.json','data/tetanusmod/worldgen/structure_set/workshops.json','data/tetanusmod/worldgen/template_pool/workshop.json','data/tetanusmod/loot_tables/chests/workshop.json')){if(!$archive.GetEntry($resource)){throw "Missing workshop resource: $resource"}}
    $eggs=@($archive.Entries|Where-Object FullName -match '^assets/tetanusmod/models/item/(tetanized|rabid)_.+_spawn_egg.json$')
    if($eggs.Count-lt 100){throw 'Variant egg models missing'}
    $why=Read-JsonEntry 'data/tetanusmod/advancements/why_did_i_eat_that.json'
    $strange=Read-JsonEntry 'data/tetanusmod/advancements/strange_meat.json'
    if(!$why.criteria.get_salmonella-or!$strange.criteria.obtain_infected_meat){throw 'Advancement triggers changed'}
    [pscustomobject]@{Result='PASS';Jar=[IO.Path]::GetFullPath($Jar);Bytes=(Get-Item -LiteralPath $Jar).Length;SHA256=(Get-FileHash -LiteralPath $Jar -Algorithm SHA256).Hash;OfficialWrapperSHA256=$wrapperHash;Pngs=@($archive.Entries|Where-Object FullName -like '*.png').Count;MandatoryMods='Fabric API';DevelopmentCodeBundled=$false}|ConvertTo-Json
}finally{$archive.Dispose()}
